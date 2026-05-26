version: '3.8'

services:
  book-service:
    build: ./book-service
    ports:
      - "8081:8080"
    environment:
      - DB_URL=jdbc:mysql://host.docker.internal:3306/num_library
      - DB_USER=root
      - DB_PASSWORD=12345678

  frontend-service:
    build: ./frontend-service
    ports:
      - "8080:8080"
    depends_on:
      - book-service
    environment:
      - BOOK_API_URL=http://book-service:8080/api/books
EOF