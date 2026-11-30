import socket,struct,sys
s=socket.create_connection(("127.0.0.1",25599))
def pkt(i,t,b): d=struct.pack("<ii",i,t)+b.encode()+b"\0\0"; s.sendall(struct.pack("<i",len(d))+d)
def recv():
    n=struct.unpack("<i",s.recv(4))[0]; d=b""
    while len(d)<n: d+=s.recv(n-len(d))
    return d[8:-2].decode(errors="replace")
pkt(1,3,"xeno"); recv()
for c in sys.argv[1:]: pkt(2,2,c); print(c,"->",recv())
