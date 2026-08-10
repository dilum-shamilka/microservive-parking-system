# Smart Parking Management System (SPMS)

Microservices-based parking system built using Spring Boot, Eureka, Gateway.

## 🔗 Resources

* [Postman Collection](./postman_collection.json)
* [Eureka Dashboard](http://localhost:8761)

### 📥 Postman Collection

The Postman collection contains the API requests required to test the Smart Parking Management System microservices.

**Postman Collection Path:**

```text
./postman_collection.json
```

**Main API Gateway Path:**

```text
http://localhost:8080
```

The collection can be imported into Postman to test the available APIs through the API Gateway.

### 📊 Eureka Dashboard

The Eureka Server provides a dashboard to monitor and manage registered microservices.

**Eureka Dashboard Path:**

```text
http://localhost:8761
```

Open the above URL in a browser while the Eureka Server is running to view the registered services.

## 🧩 Modules

* `vehicle-service`
* `parking-space-service`
* `payment-service`
* `api-gateway`
* `eureka-server`
* `config-server`

## 💡 Features

* Vehicle management
* Smart reservation and space updates
* Payment with mock validation
* PDF receipt generation
