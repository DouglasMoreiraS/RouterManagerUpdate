# RouterManager Update

Servidor de update do RouterManager.

## Deploy via Portainer

Use este repositorio como stack Git no Portainer.

Compose path:

```text
docker-compose.yml
```

O container expoe a porta `5050` e monta o volume persistente:

```text
/opt/routermanagerupdate/data:/app/data
```

## Volume persistente

Os arquivos abaixo devem ficar no servidor, fora do Git e fora da imagem Docker:

```text
/opt/routermanagerupdate/data/version.json
/opt/routermanagerupdate/data/routermanager-*.jar
/opt/routermanagerupdate/data/routermanager.zip
/opt/routermanagerupdate/data/routermanager-install.exe
/opt/routermanagerupdate/data/clients.db
```

## Publicar nova versao do RouterManager

Copie o novo jar para `/opt/routermanagerupdate/data` e atualize o `version.json` com SHA-256.

Se estiver no servidor Linux:

```bash
cd /opt/routermanagerupdate/data
./publish-version.sh routermanager-1.1.4.jar 1.1.4 "Correcoes" false
```

Endpoints principais:

```text
GET  /app/version
GET  /app/download/latest
POST /app/clients/checkin
GET  /app/clients
```
