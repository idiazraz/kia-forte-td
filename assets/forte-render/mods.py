# Owner's mods, built procedurally on top of the stock Forte model (car normalised: length 4.5 m along Y,
# front at -Y, left side at +X, ground z=0). Exec'd from render.py after materials are set.
import bpy, bmesh, math, mathutils
V = mathutils.Vector

def mat(name, col, metal=0.0, rough=0.3, coat=0.0):
    m = bpy.data.materials.new(name)
    m.use_nodes = True
    b = m.node_tree.nodes["Principled BSDF"]
    b.inputs["Base Color"].default_value = (*col, 1)
    b.inputs["Metallic"].default_value = metal
    b.inputs["Roughness"].default_value = rough
    b.inputs["Coat Weight"].default_value = coat
    b.inputs["Coat Roughness"].default_value = 0.03
    return m

M_BLACK = mat("mod_gloss_black", (0.01, 0.01, 0.012), 0, 0.15, 1.0)
M_PAINT = mat("mod_paint", (0.86, 0.87, 0.88), 0, 0.3, 1.0)
M_GUN = mat("mod_gunmetal", (0.028, 0.03, 0.033), 1.0, 0.36)
M_DARK = mat("mod_wheel_well", (0.006, 0.006, 0.006), 0, 0.9)
M_ROTOR = mat("mod_rotor", (0.16, 0.16, 0.17), 1.0, 0.55)

def new_obj(name, bm, m):
    me = bpy.data.meshes.new(name); bm.normal_update(); bm.to_mesh(me); bm.free()
    me.materials.append(m)
    o = bpy.data.objects.new(name, me); bpy.context.scene.collection.objects.link(o)
    return o

def quad_strip(bm, rows, close=False):
    """rows: list of cross-section point lists (same length). Lofts them into faces."""
    vs = [[bm.verts.new(p) for p in r] for r in rows]
    n = len(rows[0])
    for i in range(len(vs) - 1):
        for k in range(n if close else n - 1):
            k2 = (k + 1) % n
            bm.faces.new((vs[i][k], vs[i][k2], vs[i+1][k2], vs[i+1][k]))
    if close:  # end caps
        bm.faces.new(vs[0][::-1]); bm.faces.new(vs[-1])

dg = bpy.context.evaluated_depsgraph_get()
def ray(o, d):
    h = bpy.context.scene.ray_cast(dg, V(o), V(d))
    return h[1] if h[0] else None


# ---------------- no sunroof: flat roof glass/trim -> body paint ----------------
paint = bpy.data.materials["Body_colour"]
for o in [o for o in bpy.data.objects if o.type == 'MESH' and o.data.polygons]:
    roofy = {i for i, sl in enumerate(o.material_slots) if sl.material and sl.material.name in ("__Color_A10_2", "__Color_A05_8")}
    if not roofy: continue
    M = o.matrix_world; R = M.to_3x3()
    hits = [p for p in o.data.polygons if p.material_index in roofy
            and (M @ p.center).z > 1.37 and (R @ p.normal).normalized().z > 0.96 and abs((M @ p.center).x) < 0.55 and -0.55 < (M @ p.center).y < 0.45]
    if not hits: continue
    if paint.name not in [sl.material.name for sl in o.material_slots if sl.material]: o.data.materials.append(paint)
    pi = [sl.material.name if sl.material else "" for sl in o.material_slots].index(paint.name)
    for p in hits: p.material_index = pi

# ---------------- wheels: remove stock 5-spoke, build multi-spoke gunmetal ----------------
WHEELS = [(sx, cy, 0.334) for sx in (-1, 1) for cy in (-1.348, 1.312)]
DROP = 0.035   # lower the body to match the owner's lowered stance; wheels stay put
TYRE = "Color_A09"
def in_wheel(w, r_max):
    for sx, cy, cz in WHEELS:
        if 0.55 < w.x * sx < 0.98 and math.hypot(w.y - cy, w.z - cz) < r_max: return True
    return False
done = set()
for o in [o for o in bpy.data.objects if o.type == 'MESH' and o.data.polygons]:
    if o.data in done: continue
    done.add(o.data)
    M = o.matrix_world; Mi = M.inverted()
    tyre = {i for i, sl in enumerate(o.material_slots) if sl.material and sl.material.name == TYRE}
    bm = bmesh.new(); bm.from_mesh(o.data)
    diff = {i for i, sl in enumerate(o.material_slots) if sl.material and sl.material.name == 'Color_008'}  # stock rear diffuser (messy)
    kill = [f for f in bm.faces if f.material_index in diff or in_wheel(M @ f.calc_center_median(), 0.245 if f.material_index not in tyre else 0.2)]
    bmesh.ops.delete(bm, geom=kill, context='FACES')
    for v in bm.verts:                     # drop everything that is not wheel
        w = M @ v.co
        if not in_wheel(w, 0.36): v.co = Mi @ (w - V((0, 0, DROP)))
    bm.to_mesh(o.data); bm.free()
bpy.context.view_layer.update()
dg = bpy.context.evaluated_depsgraph_get()

import numpy as np
def smooth_rows(pts, deg=4):
    """Fit y(x), z(x) with a polynomial so noisy ray hits become a clean curve."""
    xs = np.array([p.x for p in pts]); ys = np.array([p.y for p in pts]); zs = np.array([p.z for p in pts])
    fy = np.polyfit(xs, ys, deg); fz = np.polyfit(xs, zs, deg)
    return [V((x, float(np.polyval(fy, x)), float(np.polyval(fz, x)))) for x in np.linspace(xs.min(), xs.max(), 60)]

def wheel(sx, cy, cz):
    def P(r, a, d):  # radius, angle, depth outward from tyre centre plane
        return V((sx * (0.80 + d), cy + r * math.cos(a), cz + r * math.sin(a)))
    seg = 64
    # dark wheel well / backing so gaps between spokes read as depth
    bm = bmesh.new()
    quad_strip(bm, [[P(0.245, 2*math.pi*k/seg, d) for k in range(seg + 1)] for d in (-0.06, 0.07)])  # open tube: no end caps over the spokes
    quad_strip(bm, [[P(r, 2*math.pi*k/seg, -0.06) for k in range(seg + 1)] for r in (0.0, 0.245)])   # dark back wall
    new_obj("wheel_barrel", bm, M_DARK)
    # brake rotor ring
    bm = bmesh.new()
    quad_strip(bm, [[P(r, 2*math.pi*k/seg, -0.012) for k in range(seg)] for r in (0.07, 0.165)], close=False)  # sits behind the concave spokes
    for k in range(seg - 1): pass
    new_obj("wheel_rotor", bm, M_ROTOR)
    # outer lip (stepped ring) + face ring
    bm = bmesh.new()
    quad_strip(bm, [[P(r, 2*math.pi*k/seg, d) for k in range(seg + 1)] for r, d in ((0.248, 0.07), (0.25, 0.09), (0.238, 0.093), (0.226, 0.088), (0.214, 0.06))])
    new_obj("wheel_lip", bm, M_GUN)
    # 12 spokes, each forking into two toward the lip, concave (inner end sits deeper)
    bm = bmesh.new()
    def bar(r0, a0, d0, r1, a1, d1, w0, w1, t):
        u0 = V((0, -math.sin(a0), math.cos(a0))) * (w0 / 2); u1 = V((0, -math.sin(a1), math.cos(a1))) * (w1 / 2)
        n = V((sx * t / 2, 0, 0))
        p0, p1 = P(r0, a0, d0), P(r1, a1, d1)
        q = [p0 - u0 - n, p0 + u0 - n, p1 + u1 - n, p1 - u1 - n, p0 - u0 + n, p0 + u0 + n, p1 + u1 + n, p1 - u1 + n]
        v = [bm.verts.new(x) for x in q]
        for f in ((0,1,2,3), (4,7,6,5), (0,4,5,1), (1,5,6,2), (2,6,7,3), (3,7,4,0)): bm.faces.new([v[i] for i in f])
    N = 12
    for k in range(N):
        a = 2 * math.pi * k / N
        bar(0.06, a, 0.018, 0.13, a, 0.05, 0.036, 0.026, 0.03)                  # trunk of the spoke
        for s in (-1, 1):                                                         # fork
            bar(0.124, a + s * 0.012, 0.049, 0.222, a + s * 0.07, 0.083, 0.02, 0.016, 0.026)
    new_obj("wheel_spokes", bm, M_GUN)
    # hub + centre cap
    bm = bmesh.new()
    quad_strip(bm, [[P(r, 2*math.pi*k/32, d) for k in range(33)] for r, d in ((0.0, 0.026), (0.045, 0.026), (0.066, 0.016))])
    new_obj("wheel_hub", bm, M_GUN)

for w in WHEELS: wheel(*w)

# ---------------- lip spoiler along the trunk's trailing edge ----------------
edge_pts = []
for i in range(45):
    x = -0.68 + 1.36 * i / 44
    top = ray((x, 1.9, 5), (0, 0, -1))
    if not top: continue
    edge = None; y = 1.9
    while y < 2.2:
        h = ray((x, y, 5), (0, 0, -1))
        if not h or h.z < top.z - 0.05: break
        edge = h; y += 0.003
    if edge: edge_pts.append(edge)
print("spoiler samples", len(edge_pts))
if len(edge_pts) > 6:
    rows = [[V((e.x, e.y - 0.09, e.z + 0.008)), V((e.x, e.y + 0.05, e.z + 0.05)),
             V((e.x, e.y + 0.065, e.z + 0.038)), V((e.x, e.y + 0.012, e.z - 0.002))] for e in smooth_rows(edge_pts)]
    bm = bmesh.new(); quad_strip(bm, rows, close=True); new_obj("spoiler", bm, M_BLACK)

# ---------------- aftermarket rear bumper: white lower lip + black diffuser ----------------
lip = []
for i in range(37):
    x = -0.88 + 1.76 * i / 36
    low = None
    z = 0.5
    while z > 0.12:
        h = ray((x, 6, z), (0, -1, 0))
        if h and h.y > 1.95: low = h
        elif low: break
        z -= 0.008
    if not low: continue
    lip.append(low)
print("bumper samples", len(lip))
if len(lip) > 6:
    lip = [[V((b.x, b.y - 0.06, b.z + 0.012)), V((b.x, b.y + 0.012, b.z + 0.012)),
            V((b.x, b.y + 0.03, b.z - 0.035)), V((b.x, b.y - 0.02, b.z - 0.05))] for b in smooth_rows(lip)]
if len(lip) > 2:
    bm = bmesh.new(); quad_strip(bm, lip, close=True); new_obj("bumper_lip", bm, M_PAINT)
    # diffuser: vertical black insert behind the lip, undertray and fins (replaces the stock diffuser)
    mid = [r for r in lip if abs(r[0].x) < 0.62]
    if mid:
        yb = sum(r[0].y for r in mid) / len(mid); zb = sum(r[3].z for r in mid) / len(mid)
        bm = bmesh.new()
        quad_strip(bm, [[V((x, yb - 0.005, zb + 0.13)), V((x, yb - 0.005, zb - 0.01)), V((x, yb - 0.35, zb - 0.01))] for x in (-0.62, 0.62)])
        for fx in (-0.42, -0.21, 0.0, 0.21, 0.42):
            quad_strip(bm, [[V((fx + dx, yb - 0.3, zb - 0.01)), V((fx + dx, yb + 0.005, zb - 0.01)), V((fx + dx, yb + 0.005, zb - 0.055))] for dx in (-0.006, 0.006)], close=True)
        new_obj("diffuser", bm, M_BLACK)
