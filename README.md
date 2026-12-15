# Hospital Equipment Allocation

Register patients, assign medical equipment and track which bookings are still open. This university team project pairs a Spring Boot REST API with a separate English and Polish web portal.

**Java 17 · Spring Boot 3.3.7 · Thymeleaf · MongoDB · JUnit 5**

## Run locally

Install **JDK 17** and set `JAVA_HOME`. Each module includes a Maven wrapper. The first run downloads Maven and dependencies. Start both processes from the repository root in separate PowerShell terminals.

**Terminal 1 — REST API**

```powershell
cd czw10-07
.\mvnw.cmd spring-boot:run
```

Wait for the API to start, then open [the equipment list](http://localhost:8080/api/equipment). The default profile uses in-memory repositories and loads initial data. Restarting the API clears changes made during the session.

**Terminal 2 — web portal**

```powershell
cd hospital-web
.\mvnw.cmd spring-boot:run
```

Open [localhost:8081](http://localhost:8081/). On Linux or macOS, use `sh ./mvnw` in place of `.\mvnw.cmd` in each module.

## Try a booking

1. [Register a patient](http://localhost:8081/register) with a unique username and fictional details.
2. [Create a booking](http://localhost:8081/reservations/new) for an available item. Leave the start time blank to start now.
3. [Filter bookings](http://localhost:8081/reservations) by username. End the booking and check that the end time appears.

The API rejects inactive patients and returns **409 Conflict** if another booking already holds the equipment. Ending a booking a second time preserves the original end time.

## How the modules fit together

| Component | Responsibility |
| --- | --- |
| [Web portal](hospital-web/src/main/java/pl/lodz/p/edu/hospitalweb) · 8081 | Renders Thymeleaf forms and calls the API through Spring `RestClient`. Set `hospital.api.base-url` to change the API address. |
| [REST API](czw10-07/src/main/java/pl/lodz/p/edu/hospital/controller) · 8080 | Validates requests and maps domain errors to HTTP responses. |
| [Reservation service](czw10-07/src/main/java/pl/lodz/p/edu/hospital/service/ReservationService.java) | Checks patient status and equipment availability before saving a reservation. The write lock coordinates requests within one API process. |
| [Repositories](czw10-07/src/main/java/pl/lodz/p/edu/hospital/repository) | Switch between in-memory storage and MongoDB using a Spring profile. |

## API example

Run this in a third PowerShell terminal with the API running. It creates a fictional patient and a new item, opens a booking and retrieves it by ID.

```powershell
$api = 'http://localhost:8080/api'
$suffix = [guid]::NewGuid().ToString('N').Substring(0, 8)
$patient = @{ login = "demo$suffix"; role = 'PATIENT'; firstName = 'Alex'; lastName = 'Demo' }
$item = @{ name = 'Demo scanner'; serialNumber = "SN-$suffix" }
$p = Invoke-RestMethod "$api/users" -Method Post -ContentType 'application/json' -Body ($patient | ConvertTo-Json)
$e = Invoke-RestMethod "$api/equipment" -Method Post -ContentType 'application/json' -Body ($item | ConvertTo-Json)
$body = @{ patientId = $p.id; equipmentId = $e.id } | ConvertTo-Json
$r = Invoke-RestMethod "$api/reservations" -Method Post -ContentType 'application/json' -Body $body
Invoke-RestMethod "$api/reservations/$($r.id)"
```

To release the item, send `POST /api/reservations/{id}/end`. Use `GET /api/reservations?login={login}` to retrieve the patient's bookings.

## Persist bookings with MongoDB

Stop the in-memory API first. Start a local MongoDB instance, then run the following from the repository root.

```powershell
cd czw10-07
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mongo"
```

The [MongoDB profile](czw10-07/src/main/resources/application-mongo.properties) defaults to `127.0.0.1:27017` and the `hospital_allocation` database. Override `MONGO_URI` and `MONGO_DATABASE` in the API process if needed. Use a dedicated development database and fictional records.

## Tests

```powershell
cd czw10-07
.\mvnw.cmd test
```

The [integration suite](czw10-07/src/test/java/pl/lodz/p/edu/hospital/HospitalAllocationAppApplicationTests.java) starts the API on a random port and exercises it over HTTP. It covers patient and equipment changes, invalid inputs, duplicate usernames, booking conflicts and end-time rules.
