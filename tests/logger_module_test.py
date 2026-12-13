import subprocess
import base64
import re


def main():
    print("runing process...")
    global p
    p = subprocess.Popen(
        ["perl", "services/log/logger.pl"],
        stdin=subprocess.PIPE,
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        text=True,
        bufsize=1,
    )

    def write(filename="test.txt", text="hi, this is a test"):
        m = "write(" + base64.b64encode(f"{text},{filename}".encode()).hex() + ")"
        p.stdin.write(m)
        p.stdin.flush()
        res = p.stdout.read()
        if re.match("/failed:can't open:/", res) != None:
            if re.match("/ok/", res):
                return 0
            else:
                return "wrrite returns a unexpected string"
        else:
            return f"wrrite iternal error: {res}"

    print("runing write test...")
    write()


if __name__ == "__main__":
    print("start debuging...")
    main()
