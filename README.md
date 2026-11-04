### как запустить

``` bash
cd /Users/kirich/Downloads/musicservice
docker compose up -d --wait
set -a
source .env
set +a
./mvnw spring-boot:run
```