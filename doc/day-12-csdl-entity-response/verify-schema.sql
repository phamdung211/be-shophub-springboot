USE [shophub_db];
GO

SELECT t.name AS table_name, c.name AS column_name, TYPE_NAME(c.user_type_id) AS data_type,
       c.max_length AS max_bytes, c.precision, c.scale, c.is_nullable,
       dc.definition AS default_value
FROM sys.tables AS t
JOIN sys.columns AS c ON c.object_id = t.object_id
LEFT JOIN sys.default_constraints AS dc ON dc.object_id = c.default_object_id
WHERE SCHEMA_NAME(t.schema_id) = N'dbo'
  AND t.name IN (N'categories', N'products', N'product_images', N'users',
                 N'product_reviews', N'carts', N'orders', N'order_items')
ORDER BY t.name, c.column_id;

SELECT fk.name, OBJECT_NAME(fk.parent_object_id) AS child_table,
       OBJECT_NAME(fk.referenced_object_id) AS parent_table, fk.is_disabled, fk.is_not_trusted
FROM sys.foreign_keys AS fk
WHERE SCHEMA_NAME(fk.schema_id) = N'dbo'
ORDER BY child_table, fk.name;

SELECT COUNT(*) AS product_count FROM dbo.products;
SELECT COUNT(*) AS review_count FROM dbo.product_reviews;
