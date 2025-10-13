# API Endpoints

The Travel Manager REST API provides endpoints for managing travel groups, travels, travelers, and expenses.

## Interactive API Documentation

The REST API is fully documented using **OpenAPI 3.0 (Swagger)**. Once the backend is running, you can explore and test the API interactively:

- **Swagger UI**: http://localhost:8081/api/swagger-ui/index.html
- **OpenAPI Specification**: http://localhost:8081/api/v3/api-docs

The Swagger UI provides:
- Complete API reference with all endpoints
- Request/response schemas
- Interactive testing capability
- Example requests and responses
- Parameter descriptions and validation rules

![Swagger UI](https://github.com/user-attachments/assets/8433a4d9-8c47-4762-96eb-41350044e5e2)

## Endpoints Overview

### Travel Groups

- `GET /api/travel-groups` - Get all travel groups
- `GET /api/travel-groups/{id}` - Get travel group by ID
- `POST /api/travel-groups` - Create travel group
- `PUT /api/travel-groups/{id}` - Update travel group
- `DELETE /api/travel-groups/{id}` - Delete travel group

### Travels

- `GET /api/travels` - Get all travels
- `GET /api/travels?groupId={groupId}` - Get travels by group
- `GET /api/travels/{id}` - Get travel by ID
- `POST /api/travels` - Create travel
- `PUT /api/travels/{id}` - Update travel
- `DELETE /api/travels/{id}` - Delete travel

### Travelers

- `GET /api/travelers` - Get all travelers
- `GET /api/travelers?travelId={travelId}` - Get travelers by travel
- `GET /api/travelers/{id}` - Get traveler by ID
- `POST /api/travelers` - Create traveler
- `PUT /api/travelers/{id}` - Update traveler
- `DELETE /api/travelers/{id}` - Delete traveler

### Expenses

- `GET /api/expenses` - Get all expenses
- `GET /api/expenses?travelId={travelId}` - Get expenses by travel
- `GET /api/expenses/{id}` - Get expense by ID
- `POST /api/expenses` - Create expense
- `PUT /api/expenses/{id}` - Update expense
- `DELETE /api/expenses/{id}` - Delete expense
- `POST /api/expenses/splits` - Create expense split
- `GET /api/expenses/{expenseId}/splits` - Get splits for expense
- `GET /api/expenses/splits/traveler/{travelerId}` - Get splits for traveler

## Testing the API

You can test the API using various tools:

### Using Swagger UI (Recommended)

1. Start the backend application
2. Navigate to http://localhost:8081/api/swagger-ui/index.html
3. Select an endpoint and click "Try it out"
4. Fill in the required parameters
5. Click "Execute" to send the request

### Using curl

```bash
# Get all travel groups
curl http://localhost:8081/api/travel-groups

# Create a travel group
curl -X POST http://localhost:8081/api/travel-groups \
  -H "Content-Type: application/json" \
  -d '{"name":"Friends Trip","description":"Group travels with friends"}'

# Create a travel
curl -X POST http://localhost:8081/api/travels \
  -H "Content-Type: application/json" \
  -d '{"name":"Barcelona 2025","destination":"Barcelona, Spain","startDate":"2025-08-01","endDate":"2025-08-10","travelGroupId":1}'
```

### Using Postman or Insomnia

Import the OpenAPI specification from http://localhost:8081/api/v3/api-docs to automatically create a collection of all available endpoints.
