#!/usr/bin/env bash

ADMIN_HEADER="X-Admin-Token: secret-admin-token"

echo "=== Тест 1: Просмотр витрины и остатка булочек (GET /buns) ==="
curl -s -X GET "http://localhost:8080/buns"
echo -e "\n"

echo "=== Тест 2: Просмотр списка покупателей (GET /buyers) ==="
curl -s -X GET "http://localhost:8080/buyers"
echo -e "\n"

echo "=== Тест 3: Админ добавляет новую булочку за 90 руб. (POST /buns) ==="
curl -s -X POST "http://localhost:8080/buns" \
  -H "Content-Type: application/json" \
  -H "$ADMIN_HEADER" \
  -d '{"price": 90}'
echo -e "\n"

echo "=== Тест 4: Попытка добавить булочку с неверным токеном (Ожидается ошибка 401) ==="
curl -s -X POST "http://localhost:8080/buns" \
  -H "Content-Type: application/json" \
  -H "X-Admin-Token: wrong-token" \
  -d '{"price": 90}'
echo -e "\n"

echo "=== Тест 5: Админ меняет цену булочки ID=1 на 55 руб. (PUT /buns/1) ==="
curl -s -X PUT "http://localhost:8080/buns/1" \
  -H "Content-Type: application/json" \
  -H "$ADMIN_HEADER" \
  -d '{"price": 55}'
echo -e "\n"

echo "=== Тест 6: Админ удаляет булочку ID=2 (DELETE /buns/2) ==="
curl -s -X DELETE "http://localhost:8080/buns/2" \
  -H "$ADMIN_HEADER"
echo -e "\n"

echo "=== Тест 7: Попытка создать VIP-покупателя без токена админа (Ожидается ошибка 401) ==="
curl -s -X POST "http://localhost:8080/buyers" \
  -H "Content-Type: application/json" \
  -d '{"status": "VIP", "wallet": 1000}'
echo -e "\n"

echo "=== Тест 8: Пополнение кошелька покупателя ID=1 до 500 руб. (PUT /buyers/1) ==="
curl -s -X PUT "http://localhost:8080/buyers/1" \
  -H "Content-Type: application/json" \
  -d '{"status": "STANDART", "wallet": 500}'
echo -e "\n"

echo "=== Тест 9: Обычный покупатель (ID=1) покупает 2 булочки (POST /buy) ==="
curl -s -X POST "http://localhost:8080/buy" \
  -H "Content-Type: application/json" \
  -d '{"buyerId": 1, "quantity": 2}'
echo -e "\n"

echo "=== Тест 10: Обычный покупатель (ID=1) пытается купить 6 булочек (Ошибка лимита > 5) ==="
curl -s -X POST "http://localhost:8080/buy" \
  -H "Content-Type: application/json" \
  -d '{"buyerId": 1, "quantity": 6}'
echo -e "\n"

echo "=== Тест 11: VIP-покупатель (ID=2) покупает булочку со скидкой 20% (POST /buy) ==="
curl -s -X POST "http://localhost:8080/buy" \
  -H "Content-Type: application/json" \
  -d '{"buyerId": 2, "quantity": 1}'
echo -e "\n"

echo "=== Тест 12: Проверка валидации — покупка отрицательного количества (Ошибка 400) ==="
curl -s -X POST "http://localhost:8080/buy" \
  -H "Content-Type: application/json" \
  -d '{"buyerId": 1, "quantity": -2}'
echo -e "\n"

echo "=== Тест 13: Попытка удалить несуществующего покупателя ID=4 (Ожидается ошибка 404) ==="
curl -s -X DELETE "http://localhost:8080/buyers/4" \
  -H "$ADMIN_HEADER"
echo -e "\n"

echo "=== Тест 14: Осмотр остатков на складе (GET /buns) ==="
curl -s -X GET "http://localhost:8080/buns"
echo -e "\n"

echo "=== Тест 15: Попытка добавить булочку БЕЗ заголовка X-Admin-Token (Ожидается ошибка 401) ==="
curl -s -X POST "http://localhost:8080/buns" \
  -H "Content-Type: application/json" \
  -d '{"price": 90}'
echo -e "\n"

echo "=== Тест 16: Попытка самоназначить статус ADMIN при регистрации (Ожидается ошибка 401) ==="
curl -s -X POST "http://localhost:8080/buyers" \
  -H "Content-Type: application/json" \
  -d '{"status": "ADMIN", "wallet": 1000}'
echo -e "\n"

echo "=== Тест 17: Попытка создать покупателя с несуществующим статусом enum (Ожидается ошибка 400) ==="
curl -s -X POST "http://localhost:8080/buyers" \
  -H "Content-Type: application/json" \
  -H "$ADMIN_HEADER" \
  -d '{"status": "SUPER_HACKER", "wallet": 1000}'
echo -e "\n"

echo "=== Тест 18: Обычный клиент (ID=1) пытается сам себе поставить статус VIP (Ожидается ошибка 401) ==="
curl -s -X PUT "http://localhost:8080/buyers/1" \
  -H "Content-Type: application/json" \
  -d '{"status": "VIP", "wallet": 370}'
echo -e "\n"

echo "=== Тест 19: Админ создает нового VIP-покупателя с балансом 1000 руб. (Успешно, 201) ==="
curl -s -X POST "http://localhost:8080/buyers" \
  -H "Content-Type: application/json" \
  -H "$ADMIN_HEADER" \
  -d '{"status": "VIP", "wallet": 1000}'
echo -e "\n"

echo "=== Тест 20: Защита VIP от бесплатной булочки за 1 рубль (Цена должна остаться 1 руб.) ==="
curl -s -X POST "http://localhost:8080/buns" \
  -H "Content-Type: application/json" \
  -H "$ADMIN_HEADER" \
  -d '{"price": 1}'
echo -e "\n"
curl -s -X POST "http://localhost:8080/buy" \
  -H "Content-Type: application/json" \
  -d '{"buyerId": 2, "bunId": 5}'
echo -e "\n"

echo "=== Тест 21: Админ (ID=3) пытается купить булочку (Ожидается ошибка 400) ==="
curl -s -X POST "http://localhost:8080/buy" \
  -H "Content-Type: application/json" \
  -d '{"buyerId": 3, "quantity": 1}'
echo -e "\n"

echo "=== Тест 22: Покупка при нехватке средств на кошельке (Ожидается ошибка 400) ==="
curl -s -X POST "http://localhost:8080/buns" \
  -H "Content-Type: application/json" \
  -H "$ADMIN_HEADER" \
  -d '{"price": 5000}'
echo -e "\n"
curl -s -X POST "http://localhost:8080/buy" \
  -H "Content-Type: application/json" \
  -d '{"buyerId": 1, "bunId": 6}'
echo -e "\n"

echo "=== Тест 23: Запрос несуществующей булочки (Ожидается ошибка 404) ==="
curl -s -X GET "http://localhost:8080/buns/999"
echo -e "\n"

echo "=== Тест 24: Неподдерживаемый HTTP-метод GET /buy (Ожидается ошибка 405) ==="
curl -s -X GET "http://localhost:8080/buy"
echo -e "\n"

echo "=== Тест 25: Попытка удалить администратора ID=3 (Ожидается ошибка 400) ==="
curl -s -X DELETE "http://localhost:8080/buyers/3" \
  -H "$ADMIN_HEADER"
echo -e "\n"

echo "=== Тест 26: Покупка с указанием bunId и отрицательным quantity=-10 (Ожидается ошибка 400) ==="
curl -s -X POST "http://localhost:8080/buy" \
  -H "Content-Type: application/json" \
  -d '{"buyerId": 1, "bunId": 6, "quantity": -10}'
echo -e "\n"

echo "=== Тест 27: Защита от переполнения int (покупка двух булочек по 1.5 млрд руб.) ==="
curl -s -X DELETE "http://localhost:8080/buns/6" \
  -H "$ADMIN_HEADER" > /dev/null
curl -s -X POST "http://localhost:8080/buns" \
  -H "Content-Type: application/json" \
  -H "$ADMIN_HEADER" \
  -d '{"price": 1500000000}'
echo -e "\n"
curl -s -X POST "http://localhost:8080/buns" \
  -H "Content-Type: application/json" \
  -H "$ADMIN_HEADER" \
  -d '{"price": 1500000000}'
echo -e "\n"
curl -s -X POST "http://localhost:8080/buy" \
  -H "Content-Type: application/json" \
  -d '{"buyerId": 1, "quantity": 2}'
echo -e "\n"
