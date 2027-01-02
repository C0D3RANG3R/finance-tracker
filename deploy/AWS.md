# Deploying to one EC2 server

Status: prepared, **not yet run on AWS**. Verify cost and steps first.

## Cost and safety
- About USD 39 a month for a t3.medium in Mumbai with public IP and 30 GB disk, before tax.
- Enable MFA and create a billing budget before launching anything.

## Server
1. Launch Ubuntu 24.04, x86_64, 4 GB RAM, 30 GB gp3 disk, in ap-south-1.
2. Security group: port 22 from **your IP only**; ports 80 and 443 from anywhere.
3. Point a domain or free subdomain at the server's public IP.
4. Install Docker: `curl -fsSL https://get.docker.com | sudo sh`

## Configure
```bash
git clone https://github.com/<owner>/finance-tracker.git && cd finance-tracker
printf 'DB_PASSWORD=%s\nDOMAIN=your.domain\nIMAGE_PREFIX=ghcr.io/<owner>/finance-tracker\nTAG=v1.0.0\n' "$(openssl rand -hex 24)" > .env
chmod 600 .env
mkdir -p backend/keys
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out backend/keys/private.pem
openssl pkey -in backend/keys/private.pem -pubout -out backend/keys/public.pem
sudo chown 10001 backend/keys/private.pem   # user id inside the backend container
sudo chmod 400 backend/keys/private.pem
chmod 644 backend/keys/public.pem
```

## Start or update
Make the GitHub packages public first (or `docker login ghcr.io` on the server).
```bash
sudo docker compose -f compose.yaml -f compose.prod.yaml --profile app pull
sudo docker compose -f compose.yaml -f compose.prod.yaml --profile app up -d --no-build
```

## Delete everything
Terminate the instance, then remove leftover volumes, snapshots, Elastic IPs,
the security group and the key pair. Check Billing a day or two later.

## Known limits
Single server (no failover), no database backups, no login rate limiting.
