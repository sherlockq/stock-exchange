# Kata: Interactive Stock Exchange

## Goal

Design and implement an interactive stock exchange for a single tradable instrument (stock). The system should accept buy and sell orders, continuously match them according to price–time priority, and publish executed trade prices as the market price.

This kata focuses on correctness, determinism, and system design trade-offs rather than financial risk management (fund check etc.).

## Functional Requirements

### Order Model

- The exchange supports **one stock only**.
- Users may place **limit orders** with:
    - side: `buy` or `sell`
    - price: integer value in pennies
    - amount: integer quantity
- Orders are assigned a **monotonically increasing sequence number** that represents arrival order.

### Matching Rules
- A buy order may match with a sell order **only if**:
    - `buy.price >= sell.price`
- Orders are matched according to **price–time priority**:
    - Highest-priced buy orders and Lowest-priced sell orders match first.
    - For buy or sell orders at the same price, **earlier orders are matched first**.
    - Example
        - Orders are placed in such order:
            1. Buy@10
            2. Buy@11
            3. Buy@11
            4. Sell@9
            5. Sell@9
            6. Sell@9
        - They'll match as
            - 2 - 4
            - 3 - 5
            - 1 - 6
- When a match occurs, **Execution price is the price of the earlier (resting) order**
    - With the above example, the execution price are such respectively: 11, 11, 10; That's due to in all three cases the buy order were placed earlier
- Orders may be **partially settled**
    - Trade quantity = `min(remaining buy amount, remaining sell amount)`
- Matching proceeds **continuously** until no further matches are possible (no more liquidity).

### Market Price
- The **market price** is defined as the price of the most recent trade.
- The market price is updated and published after every settlement.
- If no trade has occurred yet, the market price is undefined.

## Assumptions and Constraints
- Traders are assumed to always have sufficient cash and stock holdings.
- Order arrival is deterministic and strictly ordered.
- Order cancellation and modification are out of scope.
- Only settled trades affect the market price.

## Input / Output Specification

### Place Order
**Input**
- `type`: `buy` or `sell`
- `price`: integer (pennies)
- `amount`: integer

**Output**
- `seqNo`: unique order identifier

---
### Check Order State

**Input**
- `seqNo`

**Output**
- `settled`: true/false, only true when the whole order is settled
- `trades`: array of executions for this order
    - `amount`: executed quantity
    - `price`: execution price (pennies)

---

### Check Latest Market Price

**Output**
- `price`: last traded price in pennies
    - or “no trades yet” if no settlement has occurred

## Further work

After finishing the kata, consider how it'll work production-ready
- How parallelisable each function of the work could be, and what's the impact to determinism and performance
- How the functions would fit into separate sub systems in the fashion of micro-services; what are the driving forces
- How the system would work under event driven architecture
