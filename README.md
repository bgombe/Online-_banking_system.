# Online Banking System

This is a simple school project that shows a small banking system with:

- user registration
- login
- balance checking
- deposit
- withdraw
- transfer
- transaction history

It has two ways to run:

- web version, with a browser frontend
- console version, with a text menu in the terminal

## What To Run

For most demos, use the web version.

- backend starts the server
- frontend opens in the browser
- both talk to each other through `http://localhost:8080`

## How The System Works

Think of it like a small shop with two rooms:

- the frontend is the front desk the user sees
- the backend is the worker that does the banking job

The frontend sends requests like:

- "log me in"
- "create my account"
- "show my balance"
- "deposit money"

The backend receives those requests, checks the banking data, and sends back a JSON response.

## Step By Step: Web Version

1. Open a terminal in the project folder.
2. Make sure the project is compiled into the `build` folder.
3. Start the backend server:

```powershell
java -cp build ui.WebMain
```

4. Open the browser and go to:

```text
http://localhost:8080
```

5. Use the step-by-step screens:

- Welcome
- Login or create account
- Create account details
- Success screen
- Dashboard

## Step By Step: Console Version

If you want the plain text menu version, run:

```powershell
java -cp build ui.Main
```

This opens the banking system in the terminal only.

## Build The Project

If the `build` folder needs to be recreated, compile the source files first:

```powershell
javac -encoding UTF-8 -d build (Get-ChildItem -Recurse src -Filter *.java | ForEach-Object FullName)
```

## Simple Folder Guide

- `src/` contains the Java source code
- `frontend/` contains the browser files
- `build/` contains compiled Java classes
- `data/` stores saved users and accounts

## Data Storage

This project does not require a real database.

It saves data in simple files inside the `data` folder, which is enough for a school project.

## Short Explanation You Can Say In Class

> The frontend is the screen the user sees in the browser. The backend is the Java server that does the banking logic. The browser sends requests to the server, the server processes them, and then sends back the result. The app uses simple file storage instead of a database, so it stays easy to understand.

## If Something Does Not Open

Check these first:

- the backend server is still running
- the browser is using `http://localhost:8080`
- the `build` folder exists
- the project was compiled with UTF-8

