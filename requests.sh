#!/usr/bin/env bash
echo "=== Тест 1: Просмотр витрины и остатка булочек (GET /buns) ==="
curl -s -X GET "http://localhost:8080/buns"
echo -e "\n"

echo "=== Тест 2: Просмотр списка покупателей (GET /buyers) ==="
curl -s -X GET "http://localhost:8080/buyers"
echo -e "\n"

echo "=== Тест 3: Админ (ID=3) добавляет новую булочку за 90 руб. (POST /buns) ==="
curl -s -X POST "http://localhost:8080/buns?adminId=3" \
  -H "Content-Type: application/json" \
  -d '{"price": 90}'
echo -e "\n"

echo "=== Тест 4: Обычный клиент (ID=1) пытается добавить булочку (Ожидается ошибка 400) ==="
curl -s -X POST "http://localhost:8080/buns?adminId=1" \
  -H "Content-Type: application/json" \
  -d '{"price": 90}'
echo -e "\n"

echo "=== Тест 5: Админ (ID=3) меняет цену булочки ID=1 на 55 руб. (PUT /buns/1) ==="
curl -s -X PUT "http://localhost:8080/buns/1?adminId=3" \
  -H "Content-Type: application/json" \
  -d '{"price": 55}'
echo -e "\n"

echo "=== Тест 6: Админ (ID=3) удаляет булочку ID=2 (DELETE /buns/2) ==="
curl -s -X DELETE "http://localhost:8080/buns/2?adminId=3"
echo -e "\n"

echo "=== Тест 7: Создание нового VIP-покупателя с балансом 1000 руб. (POST /buyers) ==="
curl -s -X POST "http://localhost:8080/buyers" \
  -H "Content-Type: application/json" \
  -d '{"status": "VIP", "wallet": 1000}'
echo -e "\n"

echo "=== Тест 8: Пополнение кошелька покупателя ID=1 до 500 руб. (PUT /buyers/1) ==="
curl -s -X PUT "http://localhost:8080/buyers/1" \
  -H "Content-Type: application/json" \
  -d '{"status": "standart", "wallet": 500}'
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

echo "=== Тест 13: Удаление покупателя ID=4 (DELETE /buyers/4) ==="
curl -s -X DELETE "http://localhost:8080/buyers/4"
echo -e "\n"

echo "=== Тест 14: Финальный осмотр остатков на складе (GET /buns) ==="
curl -s -X GET "http://localhost:8080/buns"
echo -e "\n"

echo "=== Тест 15: Попытка добавить булочку БЕЗ adminId (Ожидается ошибка 400) ==="
curl -s -X POST "http://localhost:8080/buns" \
  -H "Content-Type: application/json" \
  -d '{"price": 90}'
echo -e "\n"

echo "=== Тест 16: Попытка самоназначить статус admin при регистрации (Ожидается ошибка 400) ==="
curl -s -X POST "http://localhost:8080/buyers" \
  -H "Content-Type: application/json" \
  -d '{"status": "admin", "wallet": 1000}'
echo -e "\n"

echo "=== Тест 17: Попытка создать покупателя с несуществующим статусом (Ожидается ошибка 400) ==="
curl -s -X POST "http://localhost:8080/buyers?adminId=3" \
  -H "Content-Type: application/json" \
  -d '{"status": "super_hacker", "wallet": 1000}'
echo -e "\n"

echo "=== Тест 18: Обычный клиент (ID=1) пытается сам себе поставить статус VIP (Ожидается ошибка 400) ==="
curl -s -X PUT "http://localhost:8080/buyers/1" \
  -H "Content-Type: application/json" \
  -d '{"status": "VIP", "wallet": 370}'
echo -e "\n"

echo "=== Тест 19: Админ (ID=3) создает нового VIP-покупателя с балансом 1000 руб. (Успешно, 201) ==="
curl -s -X POST "http://localhost:8080/buyers?adminId=3" \
  -H "Content-Type: application/json" \
  -d '{"status": "VIP", "wallet": 1000}'
echo -e "\n"

echo "=== Тест 20: Защита VIP от бесплатной булочки за 1 рубль (Цена должна остаться 1 руб.) ==="
curl -s -X POST "http://localhost:8080/buns?adminId=3" \
  -H "Content-Type: application/json" \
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
curl -s -X POST "http://localhost:8080/buns?adminId=3" \
  -H "Content-Type: application/json" \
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
