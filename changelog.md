# 0.12.0 changelog

## Changes
- Add onChange to energy and fluid storages

## Fixes
- Fix energy loss when inserting multiple times in one transaction
- Fix energy and fluid storages ignoring overridden max capacity
- Fix fluid storages not calling setFluidInTank when filled
- Fix energy and fluid storages keeping the wrong amount when a nested transaction is canceled on fabric