import subprocess, socket, time, sys
# Recovered 2026-11-24 from Antigravity scratch. Usage: ANDROID_SERIAL=<ip>:5555 python3 run_root.py "<cmd>"
# ponytail: send ONE command per call; chained "a && b; c" lines did not run (only the last output came back).

def exec_root(cmd):
    # Bounce property to trigger oneshot cmd_services daemon
    subprocess.run(['adb', 'shell', 'setprop persist.sys.cmdservice.enable disable; sleep 0.2; setprop persist.sys.cmdservice.enable enable; sleep 0.3'], check=True)
    subprocess.run(['adb', 'forward', 'tcp:9999', 'localabstract:cmd_skt'], check=True)
    
    s = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    s.settimeout(5.0)
    try:
        s.connect(('127.0.0.1', 9999))
        s.sendall(cmd.encode() + b'\n')
        out = b''
        while True:
            try:
                chunk = s.recv(4096)
                if not chunk: break
                out += chunk
                if b'Result' in chunk: break
            except socket.timeout:
                break
        res = out.decode('utf-8', errors='replace')
        # cmd_services appends "Result" at the end of output
        if res.endswith('Result'): res = res[:-6]
        return res.strip()
    finally:
        s.close()

if __name__ == '__main__':
    cmd = ' '.join(sys.argv[1:]) if len(sys.argv) > 1 else 'id'
    print(exec_root(cmd))
