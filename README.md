# 🎂 Cake Delight
## Microservices-Based Cake Ordering and Notification System

**Java 21 • Spring Boot 4.1.2 • Spring Cloud Gateway • Spring Data JPA • MySQL • RabbitMQ • Docker • Kubernetes • Postman**

**Capstone Project | CNMSE**

---

## 1. Project Introduction

Cake Delight is a backend cake-ordering application developed using a microservices architecture.

The project demonstrates how independent Spring Boot applications communicate using REST APIs and asynchronous messaging to implement a complete customer-ordering workflow.

Customers can retrieve available cakes, add cakes to a shopping cart, view and update cart items, remove individual items, place orders, and retrieve order notifications. The system also supports cake-rating functionality.

The project integrates five Spring Boot applications:

1. API Gateway
2. Catalog Service
3. Order Service
4. Notification Service
5. Rating Service

RabbitMQ handles asynchronous order events. MySQL stores application data, Docker packages the applications into containers, and Kubernetes manages their deployment.

### Project Objectives

The main objectives are to:

- Build a modular application using Spring Boot microservices.
- Implement REST APIs for cake catalog, cart, order, notification, and rating operations.
- Provide centralized routing through an API Gateway.
- Persist application data using MySQL and Spring Data JPA.
- Implement asynchronous communication between Order Service and Notification Service.
- Containerize the services using Docker.
- Deploy and manage the containers using Kubernetes.
- Validate the complete application using Postman and Kubernetes API tests.

### Main Features

| Feature | Description |
|---|---|
| Cake Catalog | Retrieve cake information and prices |
| Add to Cart | Add a cake to a customer's cart |
| View Cart | Retrieve a customer's cart items |
| Update Cart | Change the quantity of a cart item |
| Remove Cart Item | Delete a specific item from the cart |
| Checkout | Place an order based on the cart |
| Order Status | Update an existing order's status |
| RabbitMQ Events | Publish order events asynchronously |
| Notifications | Consume order events and retrieve customer notifications |
| Ratings | Retrieve average cake ratings |
| API Gateway | Route requests to the appropriate service |
| Kubernetes | Deploy and manage containerized microservices |

---

## 2. Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.1.2 | Microservice development |
| Spring Cloud Gateway | API request routing |
| Spring Web | REST API implementation |
| Spring Data JPA | Database operations |
| Hibernate | Object-relational mapping |
| MySQL 8 | Relational database |
| RabbitMQ | Asynchronous message broker |
| Maven | Dependency management and builds |
| Docker | Application containerization |
| Kubernetes | Container orchestration |
| Postman | REST API testing |
| IntelliJ IDEA | Development and debugging |
| PowerShell | Local commands and deployment verification |

### Why These Technologies?

**Spring Boot** reduces configuration overhead and makes it easier to develop standalone Java services.

**Spring Cloud Gateway** provides a common entry point and routes requests to the appropriate microservice.

**MySQL** provides persistent storage for application data.

**RabbitMQ** enables Order Service to publish events without waiting for Notification Service to finish processing them.

**Docker** packages applications with their runtime environment.

**Kubernetes** manages containerized applications and provides internal service networking.

**Postman** helps test REST APIs by sending HTTP requests and inspecting status codes and JSON responses.

---

## 3. System Architecture

Cake Delight follows a microservices architecture. Each application has a defined responsibility.

### 3.1 Architecture Diagram

```mermaid
flowchart TD
    Client["Postman / REST Client"] --> Gateway["API Gateway :8080"]

    Gateway --> Catalog["Catalog Service :8081"]
    Gateway --> Order["Order Service :8082"]
    Gateway --> Notification["Notification Service :8083"]
    Gateway --> Rating["Rating Service :8084"]

    Catalog --> CatalogDB[("catalog_db")]
    Order --> OrderDB[("order_db")]
    Notification --> NotificationDB[("notification_db")]
    Rating --> RatingDB[("rating_db")]

    Order -->|"Publishes order event"| RabbitMQ["RabbitMQ Broker"]
    RabbitMQ -->|"Delivers order event"| Notification

    Order -.->|"Retrieves cake details"| Catalog
```

### 3.2 How the Architecture Works

**Step 1 — Client request**

A client sends an HTTP request using Postman.

For example:

```http
GET http://localhost:8080/api/cakes
```

**Step 2 — API Gateway**

The API Gateway examines the URL and forwards the request to the corresponding service.

For example, `/api/cakes/**` is routed to Catalog Service.

**Step 3 — Business logic**

The selected microservice processes the request using its controller, service, and repository layers.

**Step 4 — Database operation**

Where necessary, the service retrieves or updates data in its MySQL database.

**Step 5 — API response**

The microservice returns a JSON response to the client through the API Gateway.

**Step 6 — Asynchronous processing**

When an order is placed, Order Service publishes an event to RabbitMQ. Notification Service receives the event and processes the notification independently.

---

## 4. Project Folder Structure

The project is organized into independent Spring Boot applications, Kubernetes manifests, and testing screenshots.

```text
Capstone_Accenture/
│
├── api-gateway/
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
│
├── catalog-service/
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
│
├── order-service/
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
│
├── notification-service/
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
│
├── rating-service/
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
│
├── k8s/
│   ├── api-gateway.yaml
│   ├── catalog-service.yaml
│   ├── order-service.yaml
│   ├── notification-service.yaml
│   ├── rating-service.yaml
│   └── rabbitmq.yaml
│
├── screenshots/
│   ├── postman/
│   │   ├── addtocart.png
│   │   ├── avgrating.png
│   │   ├── checkout.png
│   │   ├── getcake.png
│   │   ├── notification.png
│   │   ├── removecartitem.png
│   │   ├── updatecart.png
│   │   └── viewcart.png
│   │
│   └── screenshots/
│       ├── avgrating.png
│       ├── checkout.png
│       ├── deployments.png
│       ├── getcakes.png
│       ├── getcart.png
│       ├── project_structure.png
│       ├── rabbitmq-notify.png
│       └── services.png
│
└── README.md
```

**Note:** The diagram shows the expected core project structure. The actual repository may also contain IDE metadata and build-generated folders, which are not required to understand the source code.

### Project Structure Screenshot

![Cake Delight Project Structure](screenshots/screenshots/project_structure.png)

**Explanation:** This screenshot shows the organization of the Cake Delight project, including the microservice modules and deployment-related files.

Separating the applications makes it easier to maintain individual services and understand their responsibilities.

---

## 5. Microservices Explained

### 5.1 API Gateway

**Port:** `8080`

The API Gateway acts as the entry point for REST API requests.

Instead of requiring the client to know the port of every service, the Gateway forwards requests based on their URL paths.

#### Local Gateway Routing

| Request path | Destination |
|---|---|
| `/api/cakes/**` | Catalog Service |
| `/api/cart/**` | Order Service |
| `/api/orders/**` | Order Service |
| `/api/notifications/**` | Notification Service |
| `/api/ratings/**` | Rating Service |

Example:

```http
GET http://localhost:8080/api/cakes
```

The API Gateway forwards this request to Catalog Service on port 8081.

**Important:** The Notification Service route was added to the local Gateway configuration. The equivalent Kubernetes route must be checked separately because Kubernetes uses a different Gateway configuration.

### 5.2 Catalog Service

**Port:** `8081`

**Database:** `catalog_db`

Catalog Service manages cake information.

Cake records include information such as:

- Cake ID
- Cake name
- Description
- Category
- Price
- Availability
- Image URL

A verified cake example is Chocolate Truffle Cake, priced at ₹649.

#### Catalog API

```http
GET /api/cakes
```

This API retrieves cake information from the database.

### 5.3 Order Service

**Port:** `8082`

**Database:** `order_db`

Order Service handles customer shopping carts and order processing.

Its main responsibilities are:

- Adding cakes to a cart.
- Retrieving customer cart items.
- Updating cart item quantities.
- Removing individual cart items.
- Processing checkout.
- Updating order status.
- Publishing order events to RabbitMQ.

The service exposes REST endpoints through `CartController` and `OrderController`.

### 5.4 Notification Service

**Port:** `8083`

**Database:** `notification_db`

Notification Service processes order-related notifications.

It listens for messages from RabbitMQ and makes the resulting notifications available through its REST API.

This service demonstrates event-driven communication.

The notification endpoint is:

```http
GET /api/notifications/customer/{customerId}
```

### 5.5 Rating Service

**Port:** `8084`

**Database:** `rating_db`

Rating Service provides cake-rating functionality.

A verified endpoint is:

```http
GET /api/ratings/cake/1/average
```

A previously verified response returned an average rating of `4.5` for Cake ID `1`.

---

## 6. MySQL Database Configuration

The application uses MySQL for persistent storage.

### 6.1 Database Organization

| Database | Application |
|---|---|
| `catalog_db` | Catalog Service |
| `order_db` | Order Service |
| `notification_db` | Notification Service |
| `rating_db` | Rating Service |

Each business service is configured to use its corresponding database.

The API Gateway does not require a business-data database.

### 6.2 Start MySQL

On Windows, verify that the MySQL service is running.

In PowerShell:

```powershell
Get-Service *mysql*
```

If the service is stopped, start the appropriate installed MySQL service using Windows Services or PowerShell with administrator privileges.

Check whether MySQL is listening:

```powershell
Test-NetConnection localhost -Port 3306
```

Expected:

```text
TcpTestSucceeded : True
```

### 6.3 Create the Databases

Open a MySQL client and connect using an account with permission to create databases.

Run:

```sql
CREATE DATABASE IF NOT EXISTS catalog_db;
CREATE DATABASE IF NOT EXISTS order_db;
CREATE DATABASE IF NOT EXISTS notification_db;
CREATE DATABASE IF NOT EXISTS rating_db;
```

Verify:

```sql
SHOW DATABASES;
```

### 6.4 Spring Boot Database Configuration

A local service typically uses a JDBC URL in the following format:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/notification_db
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}
```

The database name and username must match the actual configuration of the service.

Use the corresponding database name for each business microservice.

### 6.5 Environment Variables

Actual passwords should not be written directly into the README or committed to source control.

For IntelliJ:

1. Open **Run → Edit Configurations**.
2. Select the Spring Boot application.
3. Open the Environment Variables editor.
4. Add `DB_PASSWORD` with the MySQL password.
5. For services that use RabbitMQ, add `RABBITMQ_PASSWORD`.
6. Save the configuration.
7. Restart the application.

Enter each variable separately without unnecessary quotation marks.

### 6.6 Kubernetes Database Connectivity

The tested project uses MySQL running on the Windows host.

Kubernetes containers access the host database through:

```text
host.docker.internal:3306
```

This address is specific to the tested Docker Desktop environment.

A different Kubernetes environment may require a different database host or networking configuration.

---

## 7. RabbitMQ Integration

RabbitMQ is a message broker used to exchange messages between services.

In Cake Delight, RabbitMQ connects Order Service and Notification Service.

### 7.1 Why RabbitMQ Is Used

Without asynchronous messaging, Order Service would need to directly call Notification Service and wait for notification processing.

With RabbitMQ:

- Order Service publishes an order event.
- RabbitMQ receives the event.
- Notification Service consumes the event.
- Notification processing happens independently of the original checkout request.

### 7.2 RabbitMQ Configuration

The project uses:

```text
RabbitMQ AMQP Port: 5672
RabbitMQ Queue: cake-order-queue
```

The tested Kubernetes setup uses the `rabbitmq:3-management` image.

The management interface typically uses port `15672` when exposed.

### 7.3 Order Event Flow

```mermaid
sequenceDiagram
    participant P as Postman
    participant G as API Gateway
    participant O as Order Service
    participant M as RabbitMQ
    participant N as Notification Service
    participant D as Notification Database

    P->>G: POST /api/orders/checkout/101
    G->>O: Forward request
    O->>O: Process order
    O->>M: Publish order message
    O-->>G: Checkout response
    G-->>P: Order details
    M-->>N: Deliver message
    N->>D: Save notification
    P->>G: GET customer notifications
    G->>N: Forward request
    N-->>P: Notification data
```

### 7.4 RabbitMQ Processing Steps

**Step 1:** The customer adds a cake to the cart.

**Step 2:** The customer submits the checkout request.

**Step 3:** Order Service processes the order and calculates the amount.

**Step 4:** Order Service publishes an order event to RabbitMQ.

**Step 5:** Notification Service listens to the configured RabbitMQ queue.

**Step 6:** Notification Service receives and processes the event.

**Step 7:** The customer notification can be retrieved using the Notification REST API.

### 7.5 Example RabbitMQ Log

During testing, Order Service logged a successfully published message for Order ID `9`, Customer ID `101`, and total amount `649.00`.

This demonstrates successful message publication.

The corresponding notification response should be checked to demonstrate successful consumption and persistence.

### 7.6 RabbitMQ Evidence Screenshot

![RabbitMQ Notification Evidence](screenshots/screenshots/rabbitmq-notify.png)

**Explanation:** This screenshot documents the RabbitMQ notification-related testing. The log and notification response together help demonstrate communication between Order Service and Notification Service.

---

## 8. Complete REST API Documentation

All examples in this section use the local API Gateway:

```text
http://localhost:8080
```

For Kubernetes Gateway testing, use port `8090` after starting the Gateway port-forward.

### API Summary

| No. | Operation | Method | Endpoint |
|---|---|---|---|
| 1 | Get all cakes | GET | `/api/cakes` |
| 2 | Add to cart | POST | `/api/cart` |
| 3 | View cart | GET | `/api/cart/{customerId}` |
| 4 | Update cart quantity | PUT | `/api/cart/{customerId}/items/{itemId}?quantity=3` |
| 5 | Remove cart item | DELETE | `/api/cart/{customerId}/items/{itemId}` |
| 6 | Checkout | POST | `/api/orders/checkout/{customerId}` |
| 7 | Update order status | PUT | `/api/orders/{orderId}/status?status=PLACED` |
| 8 | Get notifications | GET | `/api/notifications/customer/{customerId}` |
| 9 | Get average rating | GET | `/api/ratings/cake/{cakeId}/average` |

The public Cart Controller does not expose a Clear Customer Cart endpoint in the revised implementation.

### 8.1 Get All Cakes

**HTTP Method:** `GET`

**URL:**

```http
http://localhost:8080/api/cakes
```

**Postman Procedure:**

1. Open Postman.
2. Create a new HTTP request.
3. Select `GET`.
4. Enter the URL.
5. Set the request body to `none`.
6. Click **Send**.
7. Check the HTTP status and JSON response.

**Purpose:** Retrieve available cake information.

**Expected result:** A JSON response containing cake records.

#### Postman Screenshot

![Postman Get Cakes](screenshots/postman/getcake.png)

**Screenshot explanation:** Demonstrates that Catalog Service can retrieve cake data through the API Gateway.

### 8.2 Add Cake to Cart

**HTTP Method:** `POST`

**URL:**

```http
http://localhost:8080/api/cart
```

**Request Body:**

```json
{
  "customerId": 101,
  "cakeId": 1,
  "quantity": 1
}
```

**Postman Procedure:**

1. Select `POST`.
2. Enter the URL.
3. Open the **Body** tab.
4. Select **raw**.
5. Select **JSON**.
6. Paste the request body.
7. Click **Send**.

**Purpose:** Add the selected cake to the customer's shopping cart.

**Expected HTTP status:** `201 Created`.

The revised controller returns the success message:

```text
Item successfully added to cart.
```

The response also includes the saved cart item under `data`.

#### Postman Screenshot

![Postman Add to Cart](screenshots/postman/addtocart.png)

**Screenshot explanation:** Demonstrates successful cart-item creation.

### 8.3 View Customer Cart

**HTTP Method:** `GET`

**URL:**

```http
http://localhost:8080/api/cart/101
```

**Postman Procedure:**

1. Select `GET`.
2. Enter the URL.
3. Set the body to `none`.
4. Click **Send**.
5. Check the returned cart items.

**Purpose:** Retrieve cart items belonging to Customer ID `101`.

The revised controller returns:

```text
Cart items retrieved successfully.
```

Cart items are included under `data`.

**Important:** Record the current cart item ID. You will need it for the Update and Remove operations.

#### Postman Screenshot

![Postman View Cart](screenshots/postman/viewcart.png)

**Screenshot explanation:** Demonstrates retrieval of a customer's existing cart.

### 8.4 Update Cart Item Quantity

**HTTP Method:** `PUT`

**URL format:**

```http
http://localhost:8080/api/cart/101/items/{itemId}?quantity=3
```

Replace `{itemId}` with the ID returned by the current cart API.

**Postman Procedure:**

1. First execute `GET /api/cart/101`.
2. Copy the actual cart item ID.
3. Select `PUT`.
4. Enter the Update Cart URL with that ID.
5. Set the `quantity` query parameter to `3`.
6. Set the request body to `none`.
7. Click **Send**.
8. Execute GET Cart again to verify the new quantity.

**Purpose:** Modify the quantity of an existing cart item.

The revised controller returns:

```text
Cart item quantity updated successfully.
```

**Important:** Using an old item ID can produce `Cart item not found`, especially after checkout.

#### Postman Screenshot

![Postman Update Cart](screenshots/postman/updatecart.png)

**Screenshot explanation:** Demonstrates the ability to modify an existing cart item without creating a new one.

### 8.5 Remove Cart Item

**HTTP Method:** `DELETE`

**URL format:**

```http
http://localhost:8080/api/cart/101/items/{itemId}
```

**Postman Procedure:**

1. Execute GET Cart to identify the current cart item.
2. Copy the cart item ID.
3. Select `DELETE`.
4. Enter the URL using that ID.
5. Set the request body to `none`.
6. Click **Send**.
7. Execute GET Cart again to confirm that the item is no longer present.

**Purpose:** Remove one selected item from the customer's shopping cart.

The revised controller returns:

```json
{
  "message": "Item successfully removed from cart."
}
```

**Expected HTTP status:** `200 OK` for the revised controller.

#### Postman Screenshot

![Postman Remove Cart Item](screenshots/postman/removecartitem.png)

**Screenshot explanation:** Demonstrates successful deletion of an individual cart item.

### 8.6 Checkout and Place Order

**HTTP Method:** `POST`

**URL:**

```http
http://localhost:8080/api/orders/checkout/101
```

**Postman Procedure:**

1. Ensure the customer's cart contains at least one item.
2. Select `POST`.
3. Enter the checkout URL.
4. Set the request body to `none`.
5. Click **Send**.
6. Check the generated order ID, amount, and order status.
7. Check the Order Service console for RabbitMQ publishing activity.

**Purpose:** Place an order for the customer's cart items.

The revised controller returns:

```text
Order placed successfully.
```

The order details are included under `data`.

A successfully placed order has the status:

```text
PLACED
```

**Example:** One Chocolate Truffle Cake priced at ₹649 produces an order amount of ₹649, assuming no additional items or charges.

Checkout may clear the cart after the order is placed.

#### Postman Screenshot

![Postman Checkout](screenshots/postman/checkout.png)

**Screenshot explanation:** Demonstrates order creation and checkout processing.

### 8.7 Update Order Status

**HTTP Method:** `PUT`

**URL format:**

```http
http://localhost:8080/api/orders/{orderId}/status?status=PLACED
```

Replace `{orderId}` with an existing order ID.

The status parameter must be a valid value defined in the `CakeOrder.OrderStatus` enum.

**Postman Procedure:**

1. Obtain an existing order ID from a successful checkout response.
2. Select `PUT`.
3. Enter the status-update URL.
4. Supply a supported status value.
5. Click **Send**.
6. Verify the updated order response.

The revised controller returns:

```text
Order status updated successfully.
```

The updated order is included under `data`.

**Note:** The exact permitted status transitions depend on the implemented Order Service logic.

### 8.8 Retrieve Customer Notifications

**HTTP Method:** `GET`

**Local Gateway URL:**

```http
http://localhost:8080/api/notifications/customer/101
```

**Direct Notification Service URL:**

```http
http://localhost:8083/api/notifications/customer/101
```

**Postman Procedure:**

1. Place an order using the Checkout API.
2. Record the new order ID.
3. Wait briefly for asynchronous processing.
4. Select `GET`.
5. Enter the Notification API URL.
6. Click **Send**.
7. Locate the notification corresponding to the new order.

**Purpose:** Verify that the notification was processed after the order event was published.

#### Postman Screenshot

![Postman Notification API](screenshots/postman/notification.png)

**Screenshot explanation:** Demonstrates retrieval of customer notifications after order processing.

### 8.9 Get Average Cake Rating

**HTTP Method:** `GET`

**URL:**

```http
http://localhost:8080/api/ratings/cake/1/average
```

**Postman Procedure:**

1. Select `GET`.
2. Enter the URL.
3. Set the body to `none`.
4. Click **Send**.
5. Check the returned cake ID and average rating.

**Example Response:**

```json
{
  "cakeId": 1,
  "averageRating": 4.5
}
```

#### Postman Screenshot

![Postman Average Rating](screenshots/postman/avgrating.png)

**Screenshot explanation:** Demonstrates successful retrieval of the average rating for a cake.

---

## 9. Running the Application Locally

This section explains how to run the application using IntelliJ and local infrastructure.

### Step 1 — Install Prerequisites

Install and configure:

- Java Development Kit 21
- IntelliJ IDEA
- Maven, or use the included Maven wrapper if present
- MySQL Server
- Docker Desktop
- Postman

Verify Java:

```powershell
java -version
```

Verify Maven:

```powershell
mvn -version
```

Verify Docker:

```powershell
docker version
```

### Step 2 — Open the Project

Open IntelliJ IDEA.

Choose **File → Open** and select the `Capstone_Accenture` folder.

Allow IntelliJ to load the Maven projects and download dependencies.

### Step 3 — Start MySQL

Ensure MySQL is running on port `3306`.

Create the four required databases if they do not already exist.

Configure each business service with its database connection and credentials.

### Step 4 — Start RabbitMQ

RabbitMQ must be reachable on port `5672`.

For local development, the project can use an existing RabbitMQ instance or the Kubernetes RabbitMQ service through port-forwarding.

If using the existing Kubernetes RabbitMQ:

```powershell
kubectl port-forward -n cake-delight svc/cake-rabbitmq 5672:5672
```

Keep this terminal open.

### Step 5 — Configure Environment Variables

For services using MySQL, provide `DB_PASSWORD`.

For services using RabbitMQ, also provide `RABBITMQ_PASSWORD`.

Ensure the configured RabbitMQ username and password match the running broker.

### Step 6 — Start the Microservices

Run the Spring Boot main application class for each service.

A practical startup order is:

1. Catalog Service
2. Rating Service
3. Notification Service
4. Order Service
5. API Gateway

Check each console for a successful application startup message.

### Step 7 — Verify the Ports

The local applications use:

| Service | Port |
|---|---|
| API Gateway | 8080 |
| Catalog Service | 8081 |
| Order Service | 8082 |
| Notification Service | 8083 |
| Rating Service | 8084 |
| RabbitMQ | 5672 |

Avoid running multiple applications on the same host port.

### Step 8 — Test the API Gateway

Open Postman and execute:

```http
GET http://localhost:8080/api/cakes
```

If cake data is returned successfully, the Gateway and Catalog Service are communicating.

### Step 9 — Test the Order Workflow

Execute:

```text
POST /api/cart
GET /api/cart/101
PUT /api/cart/101/items/{itemId}?quantity=3
DELETE /api/cart/101/items/{itemId}
POST /api/orders/checkout/101
```

Add a fresh cart item before checkout if the previous item was removed.

### Step 10 — Verify Notifications

After checkout, retrieve the customer notifications and check the newly generated order ID.

This verifies the order-notification workflow.

---

## 10. Docker Containerization

Each Spring Boot application is packaged as a Docker image.

### 10.1 Why Docker?

Docker provides a consistent runtime environment for the applications.

The Docker image contains the application and the runtime components required to start it.

### 10.2 Build the Spring Boot Applications

From the project root, build each Maven application.

Example:

```powershell
cd .\catalog-service
mvn clean package -DskipTests
cd ..
```

Repeat for the remaining microservices.

**Note:** Skipping tests is intended only for packaging when tests have already been run separately. It does not replace application testing.

### 10.3 Build Docker Images

From the project root:

```powershell
docker build -t cake-catalog-service:1.0 .\catalog-service
docker build -t cake-order-service:1.0 .\order-service
docker build -t cake-notification-service:1.0 .\notification-service
docker build -t cake-rating-service:1.0 .\rating-service
docker build -t cake-api-gateway:1.0 .\api-gateway
```

These commands assume each service directory contains a working Dockerfile.

### 10.4 Verify Docker Images

Run:

```powershell
docker images
```

Confirm the required images are present.

### 10.5 RabbitMQ Docker Image

The Kubernetes deployment uses:

```text
rabbitmq:3-management
```

This image includes RabbitMQ and its management plugin.

The management image does not mean the application requires two RabbitMQ brokers.

---

## 11. Kubernetes Deployment

Kubernetes is used to manage the Docker containers.

The tested environment uses Docker Desktop Kubernetes with a kind-based node.

### 11.1 Start Docker Desktop

Open Docker Desktop and wait until Docker Engine is running.

Ensure Kubernetes is enabled and ready.

### 11.2 Verify Kubernetes

Open PowerShell:

```powershell
kubectl config current-context
```

For Docker Desktop, the context is normally:

```text
docker-desktop
```

If necessary:

```powershell
kubectl config use-context docker-desktop
```

Check the cluster:

```powershell
kubectl get nodes
```

The node should show `Ready`.

### 11.3 Create the Namespace

```powershell
kubectl create namespace cake-delight
```

If the namespace already exists, do not recreate it.

Verify:

```powershell
kubectl get namespaces
```

### 11.4 Configure Kubernetes Secrets

The project uses a Kubernetes Secret named:

```text
cake-secrets
```

It contains the keys:

```text
DB_PASSWORD
RABBITMQ_PASSWORD
```

For a fresh environment, create the Secret using the actual credentials, without storing those values in the README.

Example PowerShell workflow:

```powershell
$dbPassword = Read-Host "Enter MySQL password"
$rabbitPassword = Read-Host "Enter RabbitMQ password"

kubectl create secret generic cake-secrets `
  --namespace cake-delight `
  --from-literal=DB_PASSWORD="$dbPassword" `
  --from-literal=RABBITMQ_PASSWORD="$rabbitPassword"

Remove-Variable dbPassword, rabbitPassword
```

This assumes the Secret does not already exist.

Verify the Secret without printing its values:

```powershell
kubectl get secret cake-secrets -n cake-delight
```

**Security note:** The example uses PowerShell variables, which should be handled carefully on shared computers. Avoid recording credentials in terminal transcripts or screenshots.

### 11.5 Make Docker Images Available to Kubernetes

The tested Docker Desktop Kubernetes environment uses a kind-based node.

Locally built Docker images may need to be imported into the Kubernetes node's container runtime.

For example, after building the Catalog Service image:

```powershell
docker save -o "$env:TEMP\cake-catalog.tar" cake-catalog-service:1.0
```

Copy it into the Kubernetes node:

```powershell
docker exec desktop-control-plane mkdir -p /var/local/cake-images
```

```powershell
docker cp "$env:TEMP\cake-catalog.tar" desktop-control-plane:/var/local/cake-images/cake-catalog.tar
```

Import the image:

```powershell
docker exec desktop-control-plane ctr -n k8s.io images import /var/local/cake-images/cake-catalog.tar
```

Repeat this process for the other four locally built application images, using the corresponding image tags and archive filenames.

The `desktop-control-plane` container name applies to the tested setup and may differ in another environment.

The Kubernetes manifests use local image tags and may specify `imagePullPolicy: Never`.

### 11.6 Deploy the Applications

From the project root:

```powershell
kubectl apply -f .\k8s\
```

This applies the Kubernetes manifests in the `k8s` folder.

The manifests configure the five application deployments and RabbitMQ.

### 11.7 Check Deployment Status

```powershell
kubectl get deployments -n cake-delight
```

The tested project had six deployments:

```text
cake-api-gateway
cake-catalog-service
cake-notification-service
cake-order-service
cake-rabbitmq
cake-rating-service
```

All six were successfully observed with `1/1` ready replicas.

#### Kubernetes Deployment Screenshot

![Kubernetes Deployment Status](screenshots/screenshots/deployments.png)

**Screenshot explanation:** Demonstrates that the six application and infrastructure deployments were running in the `cake-delight` namespace.

### 11.8 Check Kubernetes Services

```powershell
kubectl get services -n cake-delight
```

Kubernetes Services provide stable internal networking for the deployed applications.

#### Kubernetes Services Screenshot

![Kubernetes Services](screenshots/screenshots/services.png)

**Screenshot explanation:** Demonstrates the internal Kubernetes services used to expose and connect the microservices.

### 11.9 Check Pods

```powershell
kubectl get pods -n cake-delight
```

Wait until the required pods are ready.

If a pod is not ready, inspect it using:

```powershell
kubectl describe pod POD_NAME -n cake-delight
```

Replace `POD_NAME` with the actual pod name.

### 11.10 View Logs

Example:

```powershell
kubectl logs -n cake-delight deployment/cake-order-service --tail=50
```

For Notification Service:

```powershell
kubectl logs -n cake-delight deployment/cake-notification-service --tail=50
```

These logs help identify startup, database, and messaging problems.

---

## 12. Testing APIs in Kubernetes

Kubernetes testing is important because it verifies the deployed containerized applications, not only the locally running Spring Boot applications.

### 12.1 Start API Gateway Port-Forwarding

Open PowerShell:

```powershell
kubectl port-forward -n cake-delight svc/cake-api-gateway 8090:8080
```

Keep this terminal open.

The Gateway is now available at:

```text
http://localhost:8090
```

### 12.2 Start Notification Service Port-Forwarding

Open another PowerShell window:

```powershell
kubectl port-forward -n cake-delight svc/cake-notification-service 8093:8083
```

Keep this terminal open.

Notification Service is available at:

```text
http://localhost:8093
```

### 12.3 Test Catalog Service

**Method:** `GET`

```http
http://localhost:8090/api/cakes
```

The API Gateway forwards the request to the Kubernetes Catalog Service.

#### Kubernetes Catalog API Screenshot

![Kubernetes Get Cakes](screenshots/screenshots/getcakes.png)

**Explanation:** Demonstrates that cake information can be retrieved through the Kubernetes-hosted API Gateway.

### 12.4 Test Cart Retrieval

**Method:** `GET`

```http
http://localhost:8090/api/cart/101
```

#### Kubernetes Cart API Screenshot

![Kubernetes Get Cart](screenshots/screenshots/getcart.png)

**Explanation:** Demonstrates that the Kubernetes Order Service can retrieve customer cart data.

### 12.5 Test Checkout

**Method:** `POST`

```http
http://localhost:8090/api/orders/checkout/101
```

The customer's cart must contain an item before checkout.

#### Kubernetes Checkout Screenshot

![Kubernetes Checkout](screenshots/screenshots/checkout.png)

**Explanation:** Demonstrates order placement through the Kubernetes API Gateway.

### 12.6 Verify RabbitMQ Notification

**Method:** `GET`

```http
http://localhost:8093/api/notifications/customer/101
```

Check whether the notification for the newly created order appears.

#### RabbitMQ Integration Screenshot

![Kubernetes RabbitMQ Notification](screenshots/screenshots/rabbitmq-notify.png)

**Explanation:** Documents the order-notification integration tested in the containerized environment.

### 12.7 Test Rating Service

**Method:** `GET`

```http
http://localhost:8090/api/ratings/cake/1/average
```

#### Kubernetes Rating API Screenshot

![Kubernetes Average Rating](screenshots/screenshots/avgrating.png)

**Explanation:** Demonstrates that Rating Service is accessible through the Kubernetes API Gateway.

### 12.8 Kubernetes Testing Summary

| Test | URL | Purpose |
|---|---|---|
| Get Cakes | `localhost:8090/api/cakes` | Verify Catalog Service |
| Get Cart | `localhost:8090/api/cart/101` | Verify Order Service |
| Checkout | `localhost:8090/api/orders/checkout/101` | Verify order processing |
| Notifications | `localhost:8093/api/notifications/customer/101` | Verify notification retrieval |
| Average Rating | `localhost:8090/api/ratings/cake/1/average` | Verify Rating Service |

These tests provide evidence that the deployed services can process REST requests and participate in the complete ordering workflow.

---

## 13. End-to-End Order Processing

This section explains how all the important components work together.

### Scenario: Customer Orders a Chocolate Truffle Cake

**Customer ID:** `101`

**Cake ID:** `1`

**Cake Price:** ₹649

**Initial Quantity:** `1`

### Step 1 — Browse Cakes

The customer retrieves the available cakes using the Catalog API.

### Step 2 — Add Cake to Cart

The customer sends a POST request to add Cake ID 1 to the cart.

### Step 3 — View Cart

The customer retrieves the cart to verify that the item was added.

### Step 4 — Update Quantity

The customer can change the cake quantity using the Update Cart API.

For example, quantity `3` produces a subtotal of ₹1,947 for a ₹649 cake, assuming no other items or charges.

### Step 5 — Remove an Item

The customer can remove an unwanted cart item using the Remove Cart Item API.

### Step 6 — Prepare Cart for Checkout

After testing removal, add a cake again so the cart is not empty.

### Step 7 — Checkout

The customer sends the checkout request.

Order Service processes the order and returns the order details.

### Step 8 — Publish RabbitMQ Event

Order Service publishes an order event to RabbitMQ.

### Step 9 — Process Notification

Notification Service consumes the RabbitMQ message and processes the notification.

### Step 10 — Verify Notification

The Notification API is called to retrieve the customer's notifications.

The newly created order ID should appear in the corresponding notification.

### Step 11 — Verify Cake Rating

The Rating API is called to retrieve the cake's average rating.

This completes the demonstration of the major application components.

---

## 14. Testing Evidence and Screenshots

The project includes two groups of testing evidence.

### Group A — Postman REST API Testing

| Screenshot | Functionality |
|---|---|
| `getcake.png` | Retrieve cakes |
| `addtocart.png` | Add cart item |
| `viewcart.png` | Retrieve cart |
| `updatecart.png` | Update quantity |
| `removecartitem.png` | Remove item |
| `checkout.png` | Place order |
| `notification.png` | Retrieve notifications |
| `avgrating.png` | Retrieve average rating |

### Group B — Project and Kubernetes Testing

| Screenshot | Functionality |
|---|---|
| `project_structure.png` | Project organization |
| `deployments.png` | Kubernetes deployments |
| `services.png` | Kubernetes Services |
| `getcakes.png` | Kubernetes Catalog API |
| `getcart.png` | Kubernetes Cart API |
| `checkout.png` | Kubernetes checkout |
| `rabbitmq-notify.png` | RabbitMQ notification evidence |
| `avgrating.png` | Kubernetes Rating API |

**Total:** 16 distinct filenames are listed above, representing 8 Postman images and 8 additional project/Kubernetes images.

Screenshots should be treated as testing evidence. Their actual status codes and response bodies should be checked before making specific claims about successful execution.

---

## 15. Common Errors and Troubleshooting

### 15.1 Database Connection Error

**Symptom:**

```text
Unable to determine Dialect without JDBC metadata
```

**Possible causes:**

- MySQL is not running.
- The database URL is incorrect.
- The database does not exist.
- The database credentials are incorrect.
- The required environment variable is missing.

**Resolution:**

Check MySQL connectivity, database configuration, and environment variables.

### 15.2 RabbitMQ Connection Refused

**Symptom:**

```text
Attempting to connect to: [localhost:5672]
Connection refused
```

**Possible cause:** RabbitMQ is not reachable at the configured host and port.

**Resolution:**

Verify connectivity:

```powershell
Test-NetConnection localhost -Port 5672
```

If using Kubernetes RabbitMQ, ensure the cluster is running and start the RabbitMQ port-forward.

### 15.3 Kubernetes API Server Unreachable

**Symptom:**

```text
Unable to connect to the server
```

**Possible cause:** Docker Desktop Kubernetes is stopped or the configured cluster context is unavailable.

**Resolution:**

Start Docker Desktop, verify Kubernetes readiness, and run:

```powershell
kubectl get nodes
```

### 15.4 API Gateway Returns 404

**Symptom:** A service works directly on its own port but returns `404 Not Found` through the API Gateway.

**Possible cause:** The Gateway route is missing or incorrectly configured.

**Resolution:**

Verify the route path, destination URI, and route index.

Each route must have a unique configuration index.

### 15.5 Cart Item Not Found

**Symptom:**

```text
Cart item not found
```

**Possible cause:** The item ID is incorrect or the cart item was already removed during checkout.

**Resolution:**

Retrieve the current cart and use the actual item ID.

### 15.6 Port Already in Use

**Symptom:** An application or port-forward cannot bind to its configured port.

**Possible cause:** Another application is already using that port.

**Resolution:**

Identify the existing process or select a different local port.

Avoid running a local microservice and its Kubernetes port-forward on the same host port.

### 15.7 Notification Not Appearing

**Possible causes:**

- RabbitMQ is unavailable.
- The message publisher cannot connect.
- Notification Service is not consuming messages.
- The consumer is connected to a different broker.
- Multiple consumers are sharing the same queue.
- The notification has not yet been processed.

**Resolution:**

Check the Order Service publishing logs, RabbitMQ connectivity, Notification Service logs, and the Notification API response.

---

## 16. Security and Configuration

The application uses environment variables and Kubernetes Secrets to avoid placing actual passwords directly into application configuration files.

### Environment Variables

```text
DB_PASSWORD
RABBITMQ_PASSWORD
```

### Kubernetes Secret

```text
cake-secrets
```

### Security Practices

- Do not commit actual passwords.
- Do not include `.env` files containing credentials in the submission ZIP.
- Do not expose database credentials in screenshots.
- Use Kubernetes Secrets for sensitive deployment configuration.
- Avoid placing actual passwords directly into README examples.

The local development environment and Kubernetes environment can use different database and RabbitMQ hostnames.

---

## 17. Future Enhancements

Possible improvements include:

- Customer authentication and authorization.
- Web-based frontend.
- Advanced cake search and filtering.
- Payment gateway integration.
- Order tracking.
- Centralized monitoring and logging.
- Automated CI/CD pipelines.
- Enhanced notification delivery through email or SMS.

These are proposed enhancements and are not claimed as implemented features.

---


## 18. Conclusion

Cake Delight is a microservices-based cake-ordering backend developed using Java and Spring Boot.

The project demonstrates how independent services can work together to support cake browsing, cart management, order placement, notification processing, and rating retrieval.

MySQL provides persistence, Spring Cloud Gateway routes REST API requests, and RabbitMQ enables asynchronous communication between Order Service and Notification Service.

Docker and Kubernetes are used to package and deploy the applications.

Postman screenshots and Kubernetes testing evidence document the application's functionality and deployment.

The project provides practical experience in designing, implementing, testing, deploying, and troubleshooting a distributed backend application.

---

**Project:** Cake Delight — Microservices-Based Cake Ordering System

**Submission Filename:** `CapstoneProject_Ankita_Jadhav_CNMSE.zip`

**Technology Focus:** Java, Spring Boot, Microservices, MySQL, RabbitMQ, Docker, Kubernetes, REST APIs

