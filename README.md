# Car Rental Application

Aplikacja wypożyczalni samochodów napisana w Spring Boot.

## Uruchomienie

1. Otwórz projekt w IDE (IntelliJ, Eclipse).
2. Uruchom klasę `CarRentalApplication`.
3. Aplikacja nadsłuchuje na porcie 8080.
4. Baza danych H2 dostępna pod adresem: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:testdb`, User: `sa`, Password: `password`)

## API Endpoints

### Samochody (Cars)
- `GET /api/cars` - Lista wszystkich samochodów
- `GET /api/cars/available` - Lista dostępnych samochodów
- `POST /api/cars` - Dodanie nowego samochodu
- `PUT /api/cars/{id}` - Aktualizacja
- `DELETE /api/cars/{id}` - Usunięcie

### Wypożyczenia (Rentals)
- `GET /api/rentals` - Historia wypożyczeń
- `POST /api/rentals` - Wypożyczenie samochodu
  ```json
  {
    "car": { "id": 1 },
    "startDate": "2023-10-01",
    "endDate": "2023-10-05",
    "customerName": "Jan Kowalski"
  }
  ```
- `POST /api/rentals/{id}/return` - Zwrot samochodu
