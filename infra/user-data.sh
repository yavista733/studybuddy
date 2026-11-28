#!/bin/bash
# Script de arranque de la plantilla de lanzamiento (Amazon Linux 2023).
# Valores reales de la cuenta 099021515119 (us-east-2).
set -euo pipefail

dnf install -y java-21-amazon-corretto-headless
mkdir -p /opt/studybuddy
aws s3 cp s3://studybuddy-adjuntos-099021515119/releases/studybuddy.jar /opt/studybuddy/app.jar

# ID de la instancia y zona desde el servicio de metadatos (IMDSv2).
# El backend los devuelve en la cabecera X-Instancia y en /api/estado.
IMDS=$(curl -sX PUT http://169.254.169.254/latest/api/token -H "X-aws-ec2-metadata-token-ttl-seconds: 300")
INSTANCIA_ID=$(curl -s -H "X-aws-ec2-metadata-token: $IMDS" http://169.254.169.254/latest/meta-data/instance-id)
ZONA=$(curl -s -H "X-aws-ec2-metadata-token: $IMDS" http://169.254.169.254/latest/meta-data/placement/availability-zone)

DB_PASS=$(aws ssm get-parameter --name /studybuddy/db-password --with-decryption \
  --query Parameter.Value --output text --region us-east-2)
JWT=$(aws ssm get-parameter --name /studybuddy/jwt-secret --with-decryption \
  --query Parameter.Value --output text --region us-east-2)
COD_DOC=$(aws ssm get-parameter --name /studybuddy/codigo-docente --with-decryption \
  --query Parameter.Value --output text --region us-east-2)

cat > /etc/studybuddy.env <<EOT
DB_URL=jdbc:mysql://studybuddy-db.cbooi6q82aim.us-east-2.rds.amazonaws.com:3306/studybuddy
DB_USER=admin
DB_PASSWORD=$DB_PASS
JWT_SECRET=$JWT
CODIGO_DOCENTE=$COD_DOC
ALMACENAMIENTO=s3
S3_BUCKET=studybuddy-adjuntos-099021515119
AWS_REGION=us-east-2
CORS_ORIGIN=https://d1d38l7vaimwfh.cloudfront.net
DATOS_DEMO=true
INSTANCIA_ID=$INSTANCIA_ID
ZONA=$ZONA
EOT
chmod 600 /etc/studybuddy.env

cat > /etc/systemd/system/studybuddy.service <<'EOT'
[Unit]
Description=StudyBuddy API
After=network.target

[Service]
EnvironmentFile=/etc/studybuddy.env
WorkingDirectory=/opt/studybuddy
ExecStart=/usr/bin/java -Xms512m -Xmx1g -jar /opt/studybuddy/app.jar
Restart=always
User=ec2-user

[Install]
WantedBy=multi-user.target
EOT

systemctl daemon-reload
systemctl enable --now studybuddy
