# Case Study Scenarios to discuss

## Scenario 1: Cost Allocation and Tracking
**Situation**: The company needs to track and allocate costs accurately across different Warehouses and Stores. The costs include labor, inventory, transportation, and overhead expenses.

**Task**: Discuss the challenges in accurately tracking and allocating costs in a fulfillment environment. Think about what are important considerations for this, what are previous experiences that you have you could related to this problem and elaborate some questions and considerations

**Questions you may have and considerations:**

**Challenges and discovery.** Labor, rent and utilities may be shared across stores or products; transport invoices may arrive after the delivery period. Agree with Finance on cost centers, accounting periods, currency, inventory valuation and the distinction between direct and allocated costs. Ask which source owns each cost, how granular the data is, and whether reporting must reconcile to the general ledger.

**Strategy.** Capture direct costs against the physical warehouse record and store where possible. Allocate shared costs using agreed drivers (labor hours, pallet-days, shipment volume or floor area), with versioned rules and effective dates. Preserve the original amount, allocation basis and source reference; reconcile allocated totals to the original ledger amounts and explicitly flag unallocated costs. For example, a shared EUR 1,000 cost allocated by 60/40 pallet-days produces EUR 600 and EUR 400, not two copies of the original expense.

**Outcome.** Start with a monthly warehouse/store cost report and reconciliation, then add finer-grained reporting if it supports decisions. Experience with high-volume financial data processing suggests that traceability, completeness and reconciliation matter more than simply processing events quickly. Measure allocation completeness, reconciliation differences and time to close.

## Scenario 2: Cost Optimization Strategies
**Situation**: The company wants to identify and implement cost optimization strategies for its fulfillment operations. The goal is to reduce overall costs without compromising service quality.

**Task**: Discuss potential cost optimization strategies for fulfillment operations and expected outcomes from that. How would you identify, prioritize and implement these strategies?

**Questions you may have and considerations:**

**Challenges and discovery.** Establish the current cost per unit fulfilled, transport cost, utilization, delivery lead time and service-level targets. Ask which costs are fixed versus variable, whether warehouse capacity is genuinely interchangeable, and what contractual or geographic constraints prevent consolidation.

**Strategy.** Compare warehouses and stores using normalized cost drivers rather than raw totals. Identify underused space, inefficient routing, duplicated handling and expensive emergency shipments. Rank opportunities by expected savings, implementation cost, risk and time to benefit. Pilot a change with a small group of stores, compare against a baseline and expand only if service levels remain acceptable. Respect the existing location capacity and fulfillment limits; do not assume that fewer warehouses always means lower total cost.

**Outcome.** Track realized savings, cost per fulfilled unit, on-time delivery, stock availability and utilization. Agree a rollback criterion if service deteriorates. The initial tool should support decisions and scenario comparison, not automatically close warehouses.

## Scenario 3: Integration with Financial Systems
**Situation**: The Cost Control Tool needs to integrate with existing financial systems to ensure accurate and timely cost data. The integration should support real-time data synchronization and reporting.

**Task**: Discuss the importance of integrating the Cost Control Tool with financial systems. What benefits the company would have from that and how would you ensure seamless integration and data synchronization?

**Questions you may have and considerations:**

**Challenges and discovery.** Identify the authoritative ERP/ledger, available APIs or events, identifiers, posting rules, reporting latency targets and reconciliation ownership. Clarify whether real time means provisional operational costs or officially posted accounting entries. Ask about late adjustments, duplicate deliveries, privacy and access requirements.

**Strategy.** Use a stable integration contract with source transaction IDs, warehouse version IDs, business unit codes, amounts, currency and timestamps. Where events are supported, publish committed changes through a transactional outbox and consume idempotently; otherwise use incremental polling with checkpoints. Validate schemas, retry transient failures, quarantine invalid messages and provide replay and reconciliation. Maintain an audit trail and distinguish provisional from posted figures. Use least-privilege access and monitor lag, failures and mismatches.

**Outcome.** Finance receives timely, traceable costs without double counting. Begin with a read-only integration and reconciliation report before enabling automated posting. Experience with Kafka and asynchronous financial systems is relevant to delivery guarantees and observability; the exact technology should follow the existing financial platform.

## Scenario 4: Budgeting and Forecasting
**Situation**: The company needs to develop budgeting and forecasting capabilities f[CASE_STUDY.md](..%2F..%2F..%2F..%2FDownloads%2Ffcs-interview-code-assignment-main-5%2Fcase-study%2FCASE_STUDY.md)or its fulfillment operations. The goal is to predict future costs and allocate resources effectively.

**Task**: Discuss the importance of budgeting and forecasting in fulfillment operations and what would you take into account designing a system to support accurate budgeting and forecasting?

**Questions you may have and considerations:**

**Challenges and discovery.** Ask Finance about budget ownership, planning periods, forecast frequency, historical data quality, seasonal demand, inflation, staffing and planned warehouse changes. Separate committed costs from estimates and identify external assumptions such as fuel prices.

**Strategy.** Establish a baseline using historical actuals and operational drivers, then model fixed and variable costs separately. Keep approved budgets immutable by version and maintain rolling forecasts with documented assumptions. Support base, optimistic and adverse scenarios and compare actuals against budget and forecast. Include capacity constraints and planned replacement dates. Start with transparent driver-based models before introducing more complex forecasting.

**Outcome.** Managers can identify expected overspend early and decide whether to adjust staffing, transport or capacity. Measure forecast error, budget variance and the timeliness of corrective actions. Finance should approve changes to budget assumptions and thresholds.

## Scenario 5: Cost Control in Warehouse Replacement
**Situation**: The company is planning to replace an existing Warehouse with a new one. The new Warehouse will reuse the Business Unit Code of the old Warehouse. The old Warehouse will be archived, but its cost history must be preserved.

**Task**: Discuss the cost control aspects of replacing a Warehouse. Why is it important to preserve cost history and how this relates to keeping the new Warehouse operation within budget?

**Questions you may have and considerations:**

**Challenges and discovery.** A replacement reuses the business unit code but represents a different physical warehouse. Ask how Finance identifies assets and cost centers, when costs transfer, how depreciation and closure expenses are treated, and whether the transition includes overlapping rent, transport or staffing costs.

**Strategy.** Keep the stable business unit code for longitudinal reporting, but attribute each transaction to an immutable warehouse record/version and its effective period. Archive rather than overwrite historical records. Preserve old actuals and approved budgets; create a replacement budget with one-off transition costs and recurring operating costs. Reconcile late invoices against the correct historical warehouse and define how costs during overlap are allocated. Compare the business case against actual post-replacement costs and investigate variances.

**Outcome.** Management can compare before/after costs without losing history or double counting. Track transition spend, recurring savings, payback and service quality. Require financial approval for material deviations. The current assignment preserves warehouse history; a cost ledger and budgeting workflow would be a separate future scope.

## Instructions for Candidates
Before starting the case study, read the [BRIEFING.md](BRIEFING.md) to quickly understand the domain, entities, business rules, and other relevant details.

**Analyze the Scenarios**: Carefully analyze each scenario and consider the tasks provided. To make informed decisions about the project's scope and ensure valuable outcomes, what key information would you seek to gather before defining the boundaries of the work? Your goal is to bridge technical aspects with business value, bringing a high level discussion; no need to deep dive.
