# TODO - Online Banking System: Make runnable

## Step 1: Create proper source tree
- Create directories: `src/model`, `src/service`, `src/dao`, `src/exceptions`, `src/ui`

## Step 2: Move + rename Java files to match `public class` names
- Move/rename:
  - `account.java` -> `src/model/Account.java`
  - `currentAccount.java` -> `src/model/CurrentAccount.java`
  - `savings.java` -> `src/model/SavingsAccount.java`
  - `transaction.java` -> `src/model/Transaction.java`
  - `user.java` -> `src/model/User.java`
  - `accountDao.java` -> `src/dao/AccountDAO.java`
  - `bankingService.java` -> `src/service/BankingService.java`
  - `transactionService.java` -> `src/service/TransactionService.java`
  - `authenticationService.java` -> `src/service/AuthenticationService.java`
  - `insufficientFundsException.java` -> `src/exceptions/InsufficientFundsException.java`
  - `invalidAmountException.java` -> `src/exceptions/InvalidAmountException.java`
  - `accountNotFoundException.java` -> `src/exceptions/AccountNotFoundException.java`
  - `bankingUi.java` -> `src/ui/BankingUI.java`
  - `main.java` -> `src/ui/Main.java`

## Step 3: Fix compilation issues in model
- Fix `src/model/CurrentAccount.java` so it can update balance (add `setBalance` method to `Account` or adjust logic accordingly).
- Ensure imports compile (e.g., `AuthenticationService` uses `List` already—confirm imports after move/rename).

## Step 4: Compile and run
- Compile from source root to `build/`.
- Run `ui.Main`.

