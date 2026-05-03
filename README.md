# Krishi - Integrated Agricultural Marketplace and Advisory Platform

## Project Structure

- `frontend/` - HTML, CSS, JavaScript UI files
- `backend/` - Spring Boot API (Java + MongoDB)

## MongoDB Connection (Backend)

Backend is already configured to read Mongo URI from environment:

- `spring.data.mongodb.uri=${MONGODB_URI:mongodb://localhost:27017/krishi}`

If `MONGODB_URI` is not set, it uses local MongoDB by default.

### Run with local MongoDB

1. Start MongoDB:

```powershell
mongod --dbpath "C:\data\db"
```

2. Start backend:

```powershell
cd "C:\Users\navij\OneDrive\Desktop\vs krishi\backend";
mvn spring-boot:run
```

### Run with MongoDB Atlas

```powershell
cd "C:\Users\navij\OneDrive\Desktop\vs krishi\backend"
$env:MONGODB_URI="mongodb+srv://<user>:<pass>@<cluster>/<db>?retryWrites=true&w=majority"
mvn spring-boot:run
```

## Hosting Backend (Render + MongoDB Atlas)

1. Push this project to GitHub.
2. Create MongoDB Atlas cluster and copy the connection string.
3. In Render, create a **Web Service** from this repo.
4. Configure:
   - **Root Directory**: `backend`
   - **Build Command**: `mvn clean package -DskipTests`
   - **Start Command**: `java -jar target/krishi-platform-0.0.1-SNAPSHOT.jar`
5. Add env var:
   - `MONGODB_URI=<atlas-connection-string>`
6. Deploy.

## Hosting Frontend

Deploy `frontend/` as static site (Netlify, Vercel, GitHub Pages, or Render Static Site).

## Notes

- Backend build is verified from `backend/` with Maven.
- Backend API runs on port `8080` by default.
