# Тесты Musicservice

Для полного прогона нужен запущенный Docker. Testcontainers сам поднимет PostgreSQL и удалит контейнер после тестов. Запусти из корня проекта:

```bash
./mvnw test
```

## Моки и границы проверок

- В `ArtistServiceTest` мок `ArtistRepository`. Проверяем логику сервиса и его вызовы репозитория без SQL.
- В `ArtistWebTest` мок `ArtistService`. MockMvc проверяет реальные контроллеры, шаблон, JSON, валидацию и фильтры Spring Security. `user(...)` задаёт пользователя запроса, поэтому эти проверки не проверяют вход по паролю.
- `ArtistRepositoryTest` и `MusicserviceApplicationTests` используют реальные JPA, миграции Flyway и PostgreSQL. В сквозном тесте роль администратора задаётся через `user(...)`.

## Какие ошибки ловят тесты

| Тест | Какую ошибку ловит |
| --- | --- |
| `responsePreservesIdentifierNicknameAndCountry` | При преобразовании артиста в DTO теряется или подменяется поле. |
| `duplicateNameDoesNotReachSave` | Сервис пытается сохранить уже занятый псевдоним или не сообщает о конфликте. |
| `missingIdentifierHasDomainError` | По неизвестному UUID сервис не выдаёт ошибку «артист не найден». |
| `validFormPreservesAllFields` | Сервис не убирает пробелы вокруг псевдонима или теряет данные формы. |
| `htmlUsesExpectedModelAndTemplate` | Маршрут списка подставляет другую модель или шаблон, и артист пропадает со страницы. |
| `apiUsesPageContractAndStableSort` | JSON теряет данные страницы или контроллер передаёт неверный размер либо порядок сортировки. |
| `invalidPageStopsBeforeService` | Размер страницы за пределами допустимого диапазона доходит до сервиса. |
| `missingArtistHasJson404` | Неизвестный UUID возвращает неверный HTTP-статус или код ошибки. |
| `adminCreatesResourceWithLocation` | При создании теряется статус 201, UUID или ссылка на новый ресурс. |
| `invalidListenersQuantityHasFieldErrorAndDoesNotWrite` | Отрицательное число слушателей доходит до сервиса или не привязывается к нужному полю ошибки. |
| `anonymousWithCsrfStillNeedsAuthentication` | Анонимный пользователь с CSRF-токеном может создать артиста. |
| `userWithCsrfStillNeedsAdminRole` | Обычный пользователь с CSRF-токеном может создать артиста. |
| `adminWithoutCsrfIsRejected` | Администратор может создать артиста без CSRF-токена. |
| `deleteHasNoResponseBody` | Удаление передаёт сервису неверный UUID или нарушает контракт 204 без тела. |
| `migrationsAndSeedAreAvailable` | Миграция не применена или исходный артист отсутствует в базе. |
| `databaseRejectsDuplicateNickname` | В БД можно вставить две записи с одинаковым псевдонимом. |
| `databaseRejectsNegativeListenersQuantity` | БД принимает отрицательное число слушателей. |
| `apiWriteIsVisibleInHtmlAndDatabase` | POST сообщает о создании, но запись не находится в БД или не видна в HTML. |
