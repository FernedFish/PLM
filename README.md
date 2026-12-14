<div align=center>

# PLM

***Planadong Magsasaka: an all-in-one digital companion built for farmers who work hard but often struggle to know whether their effort is actually paying off.***

</div>

## Group Members

- **Ronzel Judiadan**
- **Nelson John Imanuel Lareña**
- **Joshua Pabaulan**
- **Glaiza Nicole Rico**
- **Rafael Victoriano**

## Project Description

PLM is a JavaFX program that helps farmers track crop and material inventory, record farm activity, estimate growing costs and sales profit, and review crop sales trends. It also stores manually entered market price observations.

## Key Features

- **Inventory and trading:** Track crops and materials, record harvests,
  purchases, sales, and material use, and review transaction history.
- **Cost calculator:** Build crop budgets from materials and other costs, then
  estimate break-even price, revenue, and profit using retail or wholesale
  prices. Sales can be recorded before a budget exists; later sales can use a
  saved budget to estimate profit.
- **Trends and alerts:** View crop sales by quarter, retain archived crops in
  reports, and receive low-stock alerts after sales or material use.
- **Accounts and market prices:** Sign in with a local account and record market
  price observations manually. Accounts on one computer share farm records.
- **Local storage:** Save records in CSV files under `data/`; a pending-state
  journal helps recover interrupted farm updates.

## Try the App

### Requirements

1. **JDK 27**

2. **JavaFX SDK 27.0.1.1**

#### Demo Account:

Username: John Farmer

Email: `john.farmer@example.com`

Password: `DemoFarmer123!`

### PowerShell

1. Clone this repository and open a terminal in the project root. Keep it as
   the working directory, and change the JDK and JavaFX paths below to match
   your installation.
2. Compile and start the app:

```powershell
$jdk = 'C:\path\to\jdk-27'
$javafx = 'C:\path\to\javafx-sdk-27.0.1.1\lib'
$sources = @('Main.java') + @(
    Get-ChildItem -Path src,controller,view,app -Recurse -Filter '*.java' -File |
        ForEach-Object { $_.FullName }
)
New-Item -ItemType Directory -Force -Path out/app | Out-Null
& "$jdk\bin\javac.exe" --module-path $javafx --add-modules javafx.controls -d out/app $sources
& "$jdk\bin\java.exe" --module-path $javafx --add-modules javafx.controls -cp out/app Main
```

### Using VS Code

1. Install the **Extension Pack for Java** and open the repository folder in VS Code.
2. On a fresh clone, copy the supplied examples into a local `.vscode/`
   folder. In PowerShell, run this from the project root:

   ```powershell
   New-Item -ItemType Directory -Force -Path .vscode | Out-Null
   Copy-Item -Path .vscode.example\*.json -Destination .vscode
   ```

3. Be guided by the `.vscode.example/` Edit `.vscode/settings.json`: replace `C:/path/to/jdk-27` with your JDK
   directory and `C:/path/to/javafx-sdk-27.0.1.1/lib/*.jar` with the JavaFX
   SDK's `lib` directory and `*.jar` pattern. 
   
   Edit `.vscode/launch.json` so
   its `--module-path` points to that same JavaFX `lib` directory without
   `*.jar`. Use forward slashes in these JSON paths, including on Windows.
4. Open **Run and Debug** and select **Run PLM with JavaFX**. The launch
   configuration starts in the repository root so the app can read `assets/`
   and `data/`.

## Program Structure

| Location | Role |
|---|---|
| `view/` | Builds the JavaFX screens and responds to user input. `DashboardView` handles the dashboard and navigation, and `MembersView` displays the team gallery. The other views build the login, inventory, buy/sell, calculator, trends, market-price, and sign-up screens. |
| `controller/` | Connects screen input to src operations. Controllers validate typed values, call the right service, and return results or messages to the views. |
| `src/inventory/` and `src/factory/` | Define crop/material records, item types, and creation of uniquely identified inventory items. |
| `src/transaction/` | `BuySellService` manages inventory, stock changes, budgets, and transaction history. `StockTransaction` and `TransactionType` describe each recorded action. |
| `src/calculator/` | Stores crop budgets, calculates growing costs and break-even values, and selects retail or wholesale pricing strategies. |
| `src/trend/` and `src/quarter/` | Summarize crop sales and group them by calendar quarter. |
| `src/storage/` | `CsvStore` creates, reads, and writes the app's CSV files. It also keeps archived items and provides CSV storage for accounts and market prices. |
| `src/auth/` and `src/market/` | Manage local account registration/login and manually entered market-price observations. |
| `src/observer/` | Notifies the app when a sale or material use leaves stock at the low-stock threshold. |
| `assets/plm-dark.css` and `assets/` | Provide the shared dark-green theme, logo, and team photos. |
| `data/` | Holds the app's CSV records. These files are loaded when the app starts. |

Typical request flow: a JavaFX view sends the user's input to its controller;
the controller validates it and calls a src service; the service updates
the data and asks `CsvStore` to save it; the controller returns a result for
the view to display.

## Design Patterns Used

| Pattern | Where it is used | Purpose |
|---|---|---|
| Strategy | `ProfitStrategy`, `RetailProfitStrategy`, `WholeSaleProfitStrategy`, and `CostCalculator` | Choose retail or wholesale pricing without changing the calculation code. |
| Observer | `StockObserver`, `LowStockAlertObserver`, and `BuySellService` | Notify the alert handler after transactions that leave stock low. |
| Simple Factory | `ItemFactory` | Create and register crop and material items while checking for duplicates. |
| Singleton-style shared context | `AppContext` | Give screens access to one set of controllers and services initialized at startup. |

## Testing

The JUnit Jupiter JAR is included in `lib/`. After the VS Code setup above,
use its **Testing** panel to run the tests. To run them from PowerShell,
install `rg` (ripgrep) and make sure it is on `PATH`, then use your JDK path:

```powershell
.\tests\run-checks.ps1 -JdkDirectory 'C:\path\to\jdk-27'
```
