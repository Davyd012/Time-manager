**Cost Estimates Placeholder**

This document is a placeholder for the future cost estimation feature in the home dashboard.

**Goals**
- Estimate cost per month and per day based on energy usage.
- Display a clear, small UI summary (monthly primary, daily secondary).

**Data Needed**
- Tariff or price per kWh (user configurable).
- Currency and locale formatting.
- Time period selection (month/day) aligned with existing energy trends.

**UI Notes**
- Primary metric: estimated monthly cost.
- Secondary metric: estimated daily cost.
- Optional: trend vs previous period when we have historical data.

**Open Questions**
- Where should tariff live (settings, user profile, project config)?
- How to handle time-of-use rates if present?
- Fallback when tariff is missing.
