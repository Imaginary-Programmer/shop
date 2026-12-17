# Основные команды для докера (ВААЩЕ лучше делать через ИНТЕРФАСЕ)
Cобрать/подгрузить образ и запустить контейнер:
```cmd
docker compose up --build -d
```
Остановить контейнеры:
```cmd
docker compose down
```
# 2 SAGA
## До саги
Товар резервировался навсегда за покупателем, который об этом не получал уведомление (в корзине пусто) 
```cmd
curl.exe localhost:8081/api/products/1
docker compose stop notify-service
echo {"productId":1,"quantity":2}>order.json
curl.exe -s -w "\nHTTP %{http_code}\n" -X POST localhost:8082/api/orders -H "Content-Type: application/json" --data-binary "@order.json"
curl.exe localhost:8081/api/products/1
curl.exe localhost:8082/api/orders
docker compose start notify-service
curl.exe localhost:8083/api/notifications
```
## С введением саги
Компенсация, ознакомиться можно в [OrderSagaOrchestrator.java](service/order/src/main/java/ru/idp/OrderSagaOrchestrator.java)
