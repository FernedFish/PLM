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

PLM helps farmers track crop and material inventory, record farm activity, estimate growing costs and sales profit, and review crop sales trends. It also stores manually entered market price observations.

## Key Features

### Inventory and Buy/Sell

The app tracks crops and farming materials separately, including their units.
Harvesting adds crop stock, selling deducts crop stock, buying materials adds
material stock, and recording material use deducts it and adds its cost to the
selected crop budget. Stock changes are recorded in transaction history.

### Cost to Grow Calculator

Given a crop's growing costs and expected yield, the calculator
returns:

- cost per unit / break-even price;
- expected revenue and profit for a chosen selling price and expected yield;
- break-even quantity at that selling price.

The calculator uses materials already in inventory. Saving a new budget
deducts its material quantities once and records material-use transactions.
Sales require a saved budget for the selected crop and record an estimated
profit using that budget's cost per expected unit.

### Crop Trends

The trend screen summarizes sales and quarterly results from transaction
history. Archived crops remain in historical reports. Low-stock alerts appear
after a sale or material use leaves 10 or fewer units in stock.

### Accounts and Market Prices

Sign-up creates a local account. Accounts on the same computer use the same
farm inventory and records. Passwords are stored as salted hashes in
`users.csv`. Market prices are entered and maintained manually in
`market_prices.csv`; these observations do not update inventory prices.

### CSV Data

The app loads its CSV data from `data/` at startup. Successful inventory,
transaction, and budget actions save their changes to CSV.

- `items.csv`: item ID, type, name, unit, starting and current quantities, price.
- `archived_items.csv`: items removed from active inventory, retained for historical reporting.
- `transactions.csv`: transaction ID, item ID, action, quantity, price, date,
  and crop name for material use.
- `budgets.csv`: budget ID, crop, quarter, growing costs, expected yield,
  prices, crop ID, and material usage rows.
- `users.csv`: account email, display name, password salt, and password hash.
- `market_prices.csv`: manually entered crop, unit, price, date, and market/source.


## Program Structure

Each part has a specific job. `Main.java` starts JavaFX, opens the CSV store,
creates the shared services, and shows the login screen. `app/AppContext.java`
keeps one shared instance of the services and controllers so every screen
works with the same data.

| Location | Role |
|---|---|
| `view/` | Builds the JavaFX screens and responds to user input. `DashboardView` handles the dashboard, menu, page navigation, and team gallery. The other views build the login, inventory, buy/sell, calculator, trends, market-price, and sign-up screens. |
| `controller/` | Connects screen input to backend operations. Controllers validate typed values, call the right service, and return results or messages to the views. |
| `backend/inventory/` and `backend/factory/` | Define crop/material records, item types, and creation of uniquely identified inventory items. |
| `backend/transaction/` | `BuySellService` manages inventory, stock changes, budgets, and transaction history. `StockTransaction` and `TransactionType` describe each recorded action. |
| `backend/calculator/` | Stores crop budgets, calculates growing costs and break-even values, and selects retail or wholesale pricing strategies. |
| `backend/trend/` and `backend/quarter/` | Summarize crop sales and group them by calendar quarter. |
| `backend/storage/` | `CsvStore` creates, reads, and writes the app's CSV files. It also keeps archived items and provides CSV storage for accounts and market prices. |
| `backend/auth/` and `backend/market/` | Manage local account registration/login and manually entered market-price observations. |
| `backend/observer/` | Notifies the app when a sale or material use leaves stock at the low-stock threshold. |
| `assets/plm-dark.css` and `assets/` | Provide the shared dark-green theme, logo, and team photos. |
| `data/` | Holds the app's CSV records. These files are loaded when the app starts. |

Typical request flow: a JavaFX view sends the user's input to its controller;
the controller validates it and calls a backend service; the service updates
the data and asks `CsvStore` to save it; the controller returns a result for
the view to display.
