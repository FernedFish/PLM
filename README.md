<div align=center>

# PLM

***Planadong Magsasaka: is an all-in-one digital companion built for farmers who work hard but often struggle to know whether their effort is actually paying off.***

</div>

## Group Members

- **Ronzel Judiadan**
- **Nelson John Imanuel Lareña**
- **Joshua Pabaulan**
- **Glaiza Nicole Rico**
- **Rafael Victoriano**

## Project Description

PLM keeps crop and vegetable inventory organized in real time, calculating the cost to grow a given amount of produce and the profit it generates, and handling both the purchase of farming materials highlights farmers’ highest and lowest-selling crops for smarter planting and pricing decisions.

## Key Features

### Inventory and Buy/Sell

The backend keeps a starting quantity and current quantity for each crop. A
purchase adds stock; a sale deducts stock. The application rejects invalid
quantities and sales that exceed the available stock, and records every action
in an in-memory transaction history.

### Cost to Grow Calculator

Given a crop's total production cost and maximum inventory, the calculator
returns:

- cost per unit / break-even price;
- expected revenue and profit for a chosen selling price and expected yield;
- break-even yield needed at that selling price.

### Crop Trends

Crop-trend analysis and visualizations are planned next. They will use the
transaction history to identify the most- and least-sold crops.

## Program Structure
