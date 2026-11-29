"""Local HTTPS fixture; requires Python cryptography. No forum credentials or requests."""
import argparse
import datetime
import http.server
import ipaddress
import ssl
from pathlib import Path

from cryptography import x509
from cryptography.hazmat.primitives import hashes, serialization
from cryptography.hazmat.primitives.asymmetric import rsa
from cryptography.x509.oid import NameOID

qa = Path(__file__).resolve().parents[2] / '.gradle/local-qa/network-transport'
parser = argparse.ArgumentParser()
parser.add_argument('action', choices=['cert', 'serve'])
parser.add_argument('--port', type=int, default=18763)
args = parser.parse_args()
if args.action == 'cert':
    (qa / 'assets').mkdir(parents=True, exist_ok=True)
    key = rsa.generate_private_key(public_exponent=65537, key_size=2048)
    now = datetime.datetime.utcnow()
    name = x509.Name([x509.NameAttribute(NameOID.COMMON_NAME, 'localhost')])
    cert = (x509.CertificateBuilder().subject_name(name).issuer_name(name).public_key(key.public_key())
            .serial_number(x509.random_serial_number())
            .not_valid_before(now - datetime.timedelta(days=1)).not_valid_after(now + datetime.timedelta(days=30))
            .add_extension(x509.SubjectAlternativeName([x509.DNSName('localhost'), x509.IPAddress(ipaddress.ip_address('127.0.0.1'))]), critical=False)
            .add_extension(x509.BasicConstraints(ca=True, path_length=None), critical=True).sign(key, hashes.SHA256()))
    (qa / 'assets/localhost.pem').write_bytes(cert.public_bytes(serialization.Encoding.PEM))
    (qa / 'localhost.key').write_bytes(key.private_bytes(serialization.Encoding.PEM, serialization.PrivateFormat.TraditionalOpenSSL, serialization.NoEncryption()))
else:
    class Handler(http.server.BaseHTTPRequestHandler):
        def respond(self):
            self.rfile.read(int(self.headers.get('Content-Length', 0)))
            print(self.command, flush=True)
            self.send_response(503)
            self.send_header('Retry-After', '0')
            self.send_header('Content-Length', '2')
            self.end_headers()
            self.wfile.write(b'{}')

        do_POST = do_PUT = do_DELETE = respond

        def log_message(self, *_):
            pass

    server = http.server.ThreadingHTTPServer(('127.0.0.1', args.port), Handler)
    context = ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
    context.load_cert_chain(qa / 'assets/localhost.pem', qa / 'localhost.key')
    server.socket = context.wrap_socket(server.socket, server_side=True)
    print(f'TLS fixture listening on localhost:{args.port}', flush=True)
    try:
        server.serve_forever()
    finally:
        server.server_close()
