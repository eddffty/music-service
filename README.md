### как запустить

``` bash
cd /Users/kirich/Downloads/musicservice
docker compose up -d --wait
set -a
source .env
set +a
./mvnw spring-boot:run
```

## Первый администратор

```zsh
export APP_BOOTSTRAP_ADMIN_ENABLED=true
export APP_BOOTSTRAP_ADMIN_USERNAME=course-admin
export APP_BOOTSTRAP_ADMIN_EMAIL=admin@example.test
export APP_BOOTSTRAP_ADMIN_FULL_NAME='Администратор курса'
export APP_BOOTSTRAP_ADMIN_AGE=30
read -rs 'APP_BOOTSTRAP_ADMIN_PASSWORD?Пароль администратора: '
export APP_BOOTSTRAP_ADMIN_PASSWORD
./mvnw spring-boot:run
```