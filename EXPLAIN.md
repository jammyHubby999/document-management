## Индексы
```text
-- 1. Для поиска по статусу
CREATE INDEX idx_documents_status ON documents(status);

-- 2. Для поиска по автору
CREATE INDEX idx_documents_author ON documents(author);

-- 3. Для фильтрации по датам
CREATE INDEX idx_documents_created_at ON documents(created_at);
```
### Запрос списка документов по списку id
```sql
EXPLAIN (ANALYZE)
SELECT * FROM documents
WHERE id IN (1, 2, 3, 4, 5, 6, 7, 8, 9, 10)
ORDER BY id;

Sort  (cost=3.09..3.12 rows=10 width=82) (actual time=0.136..0.136 rows=0 loops=1)
  Sort Key: id
  Sort Method: quicksort  Memory: 25kB
  ->  Seq Scan on documents  (cost=0.03..2.92 rows=10 width=82) (actual time=0.020..0.020 rows=0 loops=1)
"        Filter: (id = ANY ('{1,2,3,4,5,6,7,8,9,10}'::bigint[]))"
        Rows Removed by Filter: 45
Planning Time: 0.192 ms
Execution Time: 0.169 ms
```
### Запрос списка документов с фильтрацией по status, author, created_at
```sql
EXPLAIN (ANALYZE)
SELECT * FROM documents
WHERE status = 'APPROVED'
  AND created_at >= '2026-01-01'
  AND created_at <= '2026-12-31'
  AND author LIKE 'Document%';

Seq Scan on documents  (cost=0.00..3.20 rows=50 width=82) (actual time=0.285..0.298 rows=30 loops=1)
  Filter: ((created_at >= '2026-01-01 00:00:00'::timestamp without time zone) AND (created_at <= '2026-12-31 00:00:00'::timestamp without time zone) AND ((author)::text ~~ 'Document%'::text) AND ((status)::text = 'APPROVED'::text))
  Rows Removed by Filter: 15
Planning Time: 4.952 ms
Execution Time: 0.318 ms
```
### Запрос списка документов с сортировкой по created_at
```sql
EXPLAIN ANALYZE
SELECT * FROM documents
ORDER BY created_at
LIMIT 100;

Limit  (cost=4.37..4.52 rows=60 width=82) (actual time=0.699..0.704 rows=45 loops=1)
  ->  Sort  (cost=4.37..4.52 rows=60 width=82) (actual time=0.697..0.700 rows=45 loops=1)
        Sort Key: created_at
        Sort Method: quicksort  Memory: 31kB
        ->  Seq Scan on documents  (cost=0.00..2.60 rows=60 width=82) (actual time=0.017..0.021 rows=45 loops=1)
Planning Time: 0.592 ms
Execution Time: 1.297 ms
```
