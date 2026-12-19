import android.system.Os;
import android.system.OsConstants;
import java.io.FileDescriptor;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Paths;

// `iw dev <if> get|set power_save` without iw: one nl80211 generic-netlink message via android.system.Os.
// Run as root: CLASSPATH=/data/local/tmp/ps.dex app_process / Ps get|on|off [iface, default: the p2p-* interface]
public class Ps {
    static final int GENL_ID_CTRL = 16, CTRL_CMD_GETFAMILY = 3, CTRL_ATTR_FAMILY_ID = 1, CTRL_ATTR_FAMILY_NAME = 2;
    static final int NL80211_CMD_SET_POWER_SAVE = 61, NL80211_CMD_GET_POWER_SAVE = 62;
    static final int NL80211_ATTR_IFINDEX = 3, NL80211_ATTR_PS_STATE = 93;
    static final int NLM_F_REQUEST = 1, NLM_F_ACK = 4, NLMSG_ERROR = 2;
    static FileDescriptor fd;
    static int seq = 1;

    public static void main(String[] a) throws Exception {
        String op = a.length > 0 ? a[0] : "get", ifname = a.length > 1 ? a[1] : p2pIface();
        int ifindex = Integer.parseInt(new String(Files.readAllBytes(Paths.get("/sys/class/net/" + ifname + "/ifindex"))).trim());
        fd = Os.socket(OsConstants.AF_NETLINK, OsConstants.SOCK_DGRAM, 16 /* NETLINK_GENERIC */);
        // the Sprd driver never answers GET_POWER_SAVE on p2p-wlan0-0; don't hang forever
        Os.setsockoptTimeval(fd, OsConstants.SOL_SOCKET, OsConstants.SO_RCVTIMEO, android.system.StructTimeval.fromMillis(2000));
        SocketAddress kernel = (SocketAddress) Class.forName("android.system.NetlinkSocketAddress")
                .getConstructor(int.class, int.class).newInstance(0, 0);
        Os.class.getMethod("connect", FileDescriptor.class, SocketAddress.class).invoke(null, fd, kernel);

        byte[] name = "nl80211\0".getBytes("US-ASCII");
        ByteBuffer r = request(GENL_ID_CTRL, 0, CTRL_CMD_GETFAMILY, 1, attr(CTRL_ATTR_FAMILY_NAME, name));
        int family = findAttr(r, CTRL_ATTR_FAMILY_ID, 2);
        if (family < 0) throw new RuntimeException("nl80211 family not found");

        if (op.equals("combos")) { // like `iw list` "valid interface combinations": #channels = how many channels can run at once
            int len = 20;
            ByteBuffer q = ByteBuffer.allocate(len).order(ByteOrder.nativeOrder());
            q.putInt(len).putShort((short) family).putShort((short) (NLM_F_REQUEST | 0x300 /* NLM_F_DUMP */)).putInt(seq++).putInt(0);
            q.put((byte) 1 /* NL80211_CMD_GET_WIPHY */).put((byte) 0).putShort((short) 0);
            Os.write(fd, q.array(), 0, len);
            byte[] in = new byte[65536];
            while (true) {
                int n = Os.read(fd, in, 0, in.length), p = 0;
                ByteBuffer rr = ByteBuffer.wrap(in, 0, n).order(ByteOrder.nativeOrder());
                boolean done = false;
                while (p + 16 <= n) {
                    int mlen = rr.getInt(p), type = rr.getShort(p + 4) & 0xffff;
                    if (type == 3 /* NLMSG_DONE */ || type == NLMSG_ERROR) { done = true; break; }
                    for (int[] c : nested(rr, p + 20, p + mlen, 120 /* NL80211_ATTR_INTERFACE_COMBINATIONS */))
                        for (int[] comb : nested(rr, c[0], c[1], -1)) {
                            int[] ch = attrRange(rr, comb[0], comb[1], 4 /* NUM_CHANNELS */), mx = attrRange(rr, comb[0], comb[1], 2 /* MAXNUM */);
                            System.out.println("combination: max interfaces=" + (mx == null ? "?" : rr.getInt(mx[0]))
                                    + ", #channels=" + (ch == null ? "?" : rr.getInt(ch[0])));
                        }
                    p += (mlen + 3) & ~3;
                }
                if (done) return;
            }
        }
        if (op.equals("chan")) { // NL80211_CMD_GET_INTERFACE (5) -> NL80211_ATTR_WIPHY_FREQ (38), like `iw dev <if> info`
            ByteBuffer i = request(family, 0, 5, 0, attr(NL80211_ATTR_IFINDEX, u32(ifindex)));
            System.out.println(ifname + " freq=" + findAttr(i, 38, 4) + " MHz");
            return;
        }
        if (op.equals("on") || op.equals("off")) { // only these two ever write; anything else is read-only
            ByteBuffer e = request(family, NLM_F_ACK, NL80211_CMD_SET_POWER_SAVE, 0,
                    attr(NL80211_ATTR_IFINDEX, u32(ifindex)), attr(NL80211_ATTR_PS_STATE, u32(op.equals("on") ? 1 : 0)));
            int err = e.getShort(4) == NLMSG_ERROR ? e.getInt(16) : 0;
            System.out.println("set " + op + " on " + ifname + ": " + (err == 0 ? "ok" : "errno " + (-err)));
        }
        ByteBuffer g = request(family, 0, NL80211_CMD_GET_POWER_SAVE, 0, attr(NL80211_ATTR_IFINDEX, u32(ifindex)));
        int ps = findAttr(g, NL80211_ATTR_PS_STATE, 4);
        System.out.println(ifname + " (ifindex " + ifindex + ") power_save=" + (ps == 1 ? "on" : ps == 0 ? "off" : "unknown, reply " + dump(g)));
    }

    // The Wi-Fi Direct group interface is renumbered every time the group re-forms (p2p-wlan0-0, -1, ...).
    static String p2pIface() {
        String[] names = new java.io.File("/sys/class/net").list();
        if (names != null) for (String n : names) if (n.startsWith("p2p-")) return n;
        throw new RuntimeException("no p2p-* interface (Wi-Fi Direct group not up)");
    }

    // Payload range [start,end) of the first attribute `type` in [from,to), or null.
    static int[] attrRange(ByteBuffer r, int from, int to, int type) {
        for (int p = from; p + 4 <= to; ) {
            int len = r.getShort(p) & 0xffff, t = r.getShort(p + 2) & 0x3fff;
            if (len < 4) break;
            if (t == type) return new int[]{p + 4, p + len};
            p += (len + 3) & ~3;
        }
        return null;
    }

    // Children of attribute `type` in [from,to) as payload ranges; type -1 = list every attribute in the range.
    static java.util.List<int[]> nested(ByteBuffer r, int from, int to, int type) {
        java.util.List<int[]> out = new java.util.ArrayList<>();
        if (type != -1) { int[] x = attrRange(r, from, to, type); if (x != null) out.add(x); return out; }
        for (int p = from; p + 4 <= to; ) {
            int len = r.getShort(p) & 0xffff;
            if (len < 4) break;
            out.add(new int[]{p + 4, p + len});
            p += (len + 3) & ~3;
        }
        return out;
    }

    static byte[] u32(int v) { return ByteBuffer.allocate(4).order(ByteOrder.nativeOrder()).putInt(v).array(); }

    static byte[] attr(int type, byte[] payload) {
        int len = 4 + payload.length, padded = (len + 3) & ~3;
        ByteBuffer b = ByteBuffer.allocate(padded).order(ByteOrder.nativeOrder());
        b.putShort((short) len).putShort((short) type).put(payload);
        return b.array();
    }

    static ByteBuffer request(int type, int flags, int cmd, int version, byte[]... attrs) throws Exception {
        int len = 20;
        for (byte[] x : attrs) len += x.length;
        ByteBuffer b = ByteBuffer.allocate(len).order(ByteOrder.nativeOrder());
        b.putInt(len).putShort((short) type).putShort((short) (NLM_F_REQUEST | flags)).putInt(seq++).putInt(0);
        b.put((byte) cmd).put((byte) version).putShort((short) 0);
        for (byte[] x : attrs) b.put(x);
        Os.write(fd, b.array(), 0, len);
        byte[] in = new byte[8192];
        int n = Os.read(fd, in, 0, in.length);
        ByteBuffer r = ByteBuffer.wrap(in, 0, n).order(ByteOrder.nativeOrder());
        if (r.getShort(4) == NLMSG_ERROR && r.getInt(16) != 0 && (flags & NLM_F_ACK) == 0)
            throw new RuntimeException("netlink errno " + (-r.getInt(16)) + " for cmd " + cmd);
        return r;
    }

    // Attributes start after nlmsghdr (16) + genlmsghdr (4). Returns the value, or -1 if absent.
    static int findAttr(ByteBuffer r, int type, int size) {
        int end = Math.min(r.getInt(0), r.limit()), p = 20;
        while (p + 4 <= end) {
            int len = r.getShort(p) & 0xffff, t = r.getShort(p + 2) & 0x3fff;
            if (len < 4) break;
            if (t == type) return size == 2 ? r.getShort(p + 4) & 0xffff : r.getInt(p + 4);
            p += (len + 3) & ~3;
        }
        return -1;
    }

    static String dump(ByteBuffer r) {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < Math.min(r.limit(), 48); i++) s.append(String.format("%02x", r.get(i)));
        return s.toString();
    }
}
