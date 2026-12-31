# Основные команды для докера (ВААЩЕ лучше делать через ИНТЕРФАСЕ)
Cобрать/подгрузить образ и запустить контейнер:
```cmd
docker compose up --build -d
```
Остановить контейнеры:
```cmd
docker compose down
```
# 2 Saga
## До саги
Падение "уведомления". Товар резервировался навсегда за покупателем, который об этом не получал уведомление (в корзине пусто) 
```cmd
curl.exe localhost:8081/api/products/1
docker compose stop notify-service
echo {"productId":1,"quantity":2}>order.json
curl.exe -s -w "\nHTTP %{http_code}\n" -X POST localhost:8082/api/orders -H "Content-Type: application/json" --data-binary "@order.json"
curl.exe localhost:8081/api/products/1
curl.exe localhost:8082/api/orders
curl.exe localhost:8082/api/orders/<id>/saga-log
docker compose start notify-service
curl.exe localhost:8083/api/notifications
```
Падение сервиса "заказы", в котором и находится оркестратор  
## С введением саги
Компенсация, ознакомиться можно в [OrderSagaOrchestrator.java](service/order/src/main/java/ru/idp/saga/OrderSagaOrchestrator.java)  
Дополнительно можно посмотреть логи:  
```cmd
curl.exe localhost:8082/api/orders/<id>/saga-log
```

# 3 Circuit Breaker
## Каждый раз ждем 3 сек (до таймауте) при обращении к другому сервису, когда тот "молчит"
```cmd
docker compose pause product-service
echo {"productId":1,"quantity":2}>order.json
for /L %i in (1,1,5) do curl.exe -s -w "\n--- HTTP %{http_code} | time = %{time_total}s\n" -X POST localhost:8082/api/orders -H "Content-Type: application/json" --data-binary "@order.json"
docker compose unpause product-service
curl.exe -s -w "\n--- HTTP %{http_code} | time = %{time_total}s\n" -X POST localhost:8082/api/orders -H "Content-Type: application/json" --data-binary "@order.json"
```
# 4 CQRS
Разделили обработку запросов на чтение (query) и другие(command), изменяющие данные. Используется 2 БД
```cmd
docker compose stop order-db
curl.exe localhost:8082/api/orders
docker compose start order-db
```
# 5 Service Discovery
Eureka Server: http://localhost:8761  
Все сервисы регистрируются в Eureka, API Gateway маршрутизирует запросы через `lb://`.
```cmd
docker compose up -d --build
curl.exe localhost:8761
docker compose up -d --scale order-service=2
```
Проверить несколько инстансов order через Gateway:
```cmd
echo {"productId":1,"quantity":2}>order.json
curl.exe -s -X POST localhost:8080/api/orders -H "Content-Type: application/json" --data-binary "@order.json"
curl.exe localhost:8080/api/orders
```
# 6 API Gateway
Все через одно место
```cmd
curl.exe localhost:8082/api/orders
curl.exe localhost:8080/api/orders
curl.exe localhost:8081/api/products
curl.exe localhost:8080/api/products
```