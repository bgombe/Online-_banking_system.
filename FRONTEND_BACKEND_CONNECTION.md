# Frontend and Backend Connection Guide

This project is kept simple on purpose. The frontend and backend are connected through HTTP requests.

## 1. What runs the app

- The backend is started from `src/ui/WebMain.java`.
- That starts `BankingHttpServer`.
- The server listens on `http://localhost:8080`.
- The same server also serves the frontend files from the `frontend` folder.

## 2. How the frontend is opened

- Open `http://localhost:8080/` in the browser.
- The backend returns `frontend/index.html`.
- `index.html` loads `style.css` and `app.js`.
- This means the frontend and backend use the same host and port.

## 3. How the frontend talks to the backend

The JavaScript file `frontend/app.js` uses `fetch()` to call backend endpoints.

Examples:

- `POST /api/login`
- `POST /api/register`
- `GET /api/balance?accountNumber=...`
- `POST /api/deposit`
- `POST /api/withdraw`
- `POST /api/transfer`
- `GET /api/transactions?accountNumber=...`

## 4. Simple request flow

1. The user enters data in the browser form.
2. JavaScript sends the data to the backend using `fetch()`.
3. The backend reads the request and calls the service classes.
4. The service classes perform the banking logic.
5. The backend sends JSON back to the browser.
6. The browser displays the response to the user.

## 5. Why this is simple

- No separate frontend server is needed.
- No complicated framework is used.
- The backend and frontend are in one project.
- The same Java services are used by both the console app and the web app.

## 6. Database question

A real database is not a must for a school project.

This project currently uses simple file-based storage:

- `data/accounts.txt`
- `data/users.txt`

So the app can still save data without MySQL or PostgreSQL.

### When a database would be needed

- If many users are expected
- If data security must be stronger
- If the project needs advanced searching and reporting
- If the teacher specifically asks for a database

### For learning purposes

Using files is enough if the goal is to show:

- registration
- login
- deposits
- withdrawals
- transfers
- transaction history

## 7. How to explain it in class

You can say:

> I connected the frontend to the backend using HTTP requests. The browser sends JSON data with `fetch()`, the Java backend processes the banking logic, and the backend responds with JSON. I also served the frontend from the same Java server so both parts run together on `localhost:8080`.

## 8. Small improvement made

- The frontend now opens from `http://localhost:8080/`
- The backend serves the HTML, CSS, and JavaScript directly
- This makes the project easier to run and demonstrate
