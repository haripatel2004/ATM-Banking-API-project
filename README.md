# Contributing to ATMProject

Thanks for your interest in contributing to ATMProject! This document explains how to file issues and contribute code.

## ✅ How to contribute

1. Fork the repository.
2. Create a new branch with a descriptive name:
   - `feature/add-account-validation`
   - `fix/deposit-bug`
3. Make your changes.
4. Run the application and verify behavior.
5. Open a pull request with a clear description.

## 🐛 Bug reports

To report a bug, include:

- A short summary of the issue
- Steps to reproduce
- Expected behavior
- Actual behavior
- Any error messages or stack traces

## 🌟 Feature requests

For feature requests, include:

- The problem you want to solve
- Why the feature is useful
- Suggested behavior or example request/response

## 🧪 Testing

This project uses Maven. To build and run tests:

```bash
mvn clean test
```

> Note: If no automated tests exist yet, verify your changes manually by running the app and exercising the API endpoints.

## 📦 Code style

- Keep code simple and readable.
- Use descriptive names for variables and methods.
- Keep API payloads stable and backwards-compatible.

## 📣 Pull request guidelines

- Explain what you changed and why.
- Include notes on how to test the change.
- Keep commits focused and meaningful.

## 🧹 Clean up before submission

- Remove any temporary debug statements.
- Confirm the app builds successfully.
- Verify formatting and indentation.
