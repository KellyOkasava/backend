#!/usr/bin/env bash

ADMIN_HEADER="X-Admin-Token: secret-admin-token"

echo "=== Тест 1: Просмотр витрины и остатка булочек (GET /buns) ==="
curl -s -X GET "http://localhost:8080/buns"
echo -e "\n"

echo "=== Тест 2: Просмотр списка покупателей (GET /buyers) ==="
curl -s -X GET "http://localhost:8080/buyers"
echo -e "\n"

echo "=== Тест 3: Админ добавляет новую булочку с названием (POST /buns) ==="
curl -s -X POST "http://localhost:8080/buns" -H "Content-Type: application/json; charset=utf-8" -H "$ADMIN_HEADER" --data-binary @- << 'EOF'
{"price": 90, "name": "Улитка с изюмом"}
EOF
echo -e "\n"

echo "=== Тест 4: Попытка добавить булочку с неверным токеном (Ожидается ошибка 401) ==="
curl -s -X POST "http://localhost:8080/buns" -H "Content-Type: application/json; charset=utf-8" -H "X-Admin-Token: wrong-token" --data-binary @- << 'EOF'
{"price": 90}
EOF
echo -e "\n"

echo "=== Тест 5: Админ меняет цену булочки ID=1 на 55 руб. (PUT /buns/1) ==="
curl -s -X PUT "http://localhost:8080/buns/1" -H "Content-Type: application/json; charset=utf-8" -H "$ADMIN_HEADER" --data-binary @- << 'EOF'
{"price": 55, "name": "Булочка с корицей (акция)"}
EOF
echo -e "\n"

echo "=== Тест 6: Создание связанного заказа покупателя ID=1 на булочку ID=2 (POST /orders) ==="
curl -s -X POST "http://localhost:8080/orders" -H "Content-Type: application/json; charset=utf-8" --data-binary @- << 'EOF'
{"buyerId": 1, "bunId": 2, "comment": "Заберу через 15 минут"}
EOF
echo -e "\n"

echo "=== Тест 7: Проверка целостности — попытка удалить булочку ID=2, привязанную к заказу (Ожидается ошибка 400) ==="
curl -s -X DELETE "http://localhost:8080/buns/2" -H "$ADMIN_HEADER"
echo -e "\n"

echo "=== Тест 8: Проверка целостности — попытка удалить покупателя ID=1 с активным заказом (Ожидается ошибка 400) ==="
curl -s -X DELETE "http://localhost:8080/buyers/1" -H "$ADMIN_HEADER"
echo -e "\n"

echo "=== Тест 9: Проверка ссылочной целостности — создание заказа на несуществующую булочку ID=999 (Ожидается ошибка 404) ==="
curl -s -X POST "http://localhost:8080/orders" -H "Content-Type: application/json; charset=utf-8" --data-binary @- << 'EOF'
{"buyerId": 1, "bunId": 999, "comment": "Ошибка"}
EOF
echo -e "\n"

echo "=== Тест 10: Изменение связанного заказа ID=1 (PUT /orders/1) ==="
curl -s -X PUT "http://localhost:8080/orders/1" -H "Content-Type: application/json; charset=utf-8" --data-binary @- << 'EOF'
{"buyerId": 2, "comment": "Переоформлено на VIP-клиента"}
EOF
echo -e "\n"

echo "=== Тест 11: Просмотр списка всех заказов со связанными данными (GET /orders) ==="
curl -s -X GET "http://localhost:8080/orders"
echo -e "\n"

echo "=== Тест 12: Просмотр списка покупателей вместе с их заказами без N+1 (GET /buyers/with-orders) ==="
curl -s -X GET "http://localhost:8080/buyers/with-orders"
echo -e "\n"

echo "=== Тест 13: Пополнение кошелька покупателя ID=1 до 500 руб. (PUT /buyers/1) ==="
curl -s -X PUT "http://localhost:8080/buyers/1" -H "Content-Type: application/json; charset=utf-8" --data-binary @- << 'EOF'
{"status": "STANDART", "wallet": 500}
EOF
echo -e "\n"

echo "=== Тест 14: Транзакционная покупка 2 булочек покупателем ID=1 (POST /buy) ==="
curl -s -X POST "http://localhost:8080/buy" -H "Content-Type: application/json; charset=utf-8" --data-binary @- << 'EOF'
{"buyerId": 1, "quantity": 2}
EOF
echo -e "\n"

echo "=== Тест 15: Ошибка транзакции — покупка сверх лимита (> 5 булочек для STANDART), откат всех изменений ==="
curl -s -X POST "http://localhost:8080/buy" -H "Content-Type: application/json; charset=utf-8" --data-binary @- << 'EOF'
{"buyerId": 1, "quantity": 6}
EOF
echo -e "\n"

echo "=== Тест 16: Ошибка транзакции — нехватка средств на счете, баланс и заказы не меняются ==="
curl -s -X POST "http://localhost:8080/buns" -H "Content-Type: application/json; charset=utf-8" -H "$ADMIN_HEADER" --data-binary @- << 'EOF'
{"price": 5000, "name": "Золотой круассан"}
EOF
echo -e "\n"
curl -s -X POST "http://localhost:8080/buy" -H "Content-Type: application/json; charset=utf-8" --data-binary @- << 'EOF'
{"buyerId": 1, "bunId": 5}
EOF
echo -e "\n"

echo "=== Тест 17: Попытка самоназначить статус VIP без токена админа (Ожидается ошибка 401) ==="
curl -s -X POST "http://localhost:8080/buyers" -H "Content-Type: application/json; charset=utf-8" --data-binary @- << 'EOF'
{"status": "VIP", "wallet": 1000}
EOF
echo -e "\n"

echo "=== Тест 18: Админ создает нового VIP-покупателя с балансом 1000 руб. (Успешно, 201) ==="
curl -s -X POST "http://localhost:8080/buyers" -H "Content-Type: application/json; charset=utf-8" -H "$ADMIN_HEADER" --data-binary @- << 'EOF'
{"status": "VIP", "wallet": 1000}
EOF
echo -e "\n"

echo "=== Тест 19: Админ (ID=3) пытается купить булочку (Ожидается ошибка 400) ==="
curl -s -X POST "http://localhost:8080/buy" -H "Content-Type: application/json; charset=utf-8" --data-binary @- << 'EOF'
{"buyerId": 3, "quantity": 1}
EOF
echo -e "\n"

echo "=== Тест 20: Попытка удалить администратора ID=3 (Ожидается ошибка 400) ==="
curl -s -X DELETE "http://localhost:8080/buyers/3" -H "$ADMIN_HEADER"
echo -e "\n"

echo "=== Тест 21: Удаление связанного заказа ID=1 администратором (DELETE /orders/1) ==="
curl -s -X DELETE "http://localhost:8080/orders/1" -H "$ADMIN_HEADER"
echo -e "\n"

echo "=== Тест 22: Итоговый просмотр покупателей и их заказов после всех операций (GET /buyers/with-orders) ==="
curl -s -X GET "http://localhost:8080/buyers/with-orders"
echo -e "\n"