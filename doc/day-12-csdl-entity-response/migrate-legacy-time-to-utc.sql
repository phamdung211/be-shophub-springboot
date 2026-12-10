USE [shophub_db];
GO
SET XACT_ABORT ON;

-- Set only after confirming the time zone used by the old GETDATE() values.
-- Example for Vietnam: N'SE Asia Standard Time'.
DECLARE @source_time_zone sysname = NULL;

IF @source_time_zone IS NULL
    OR NOT EXISTS (SELECT 1 FROM sys.time_zone_info WHERE name = @source_time_zone)
    THROW 50012, N'Confirm and set the source time zone before migrating legacy timestamps.', 1;

BEGIN TRANSACTION;

DECLARE @columns TABLE (table_name sysname, column_name sysname);
INSERT INTO @columns VALUES
    (N'categories', N'created_at'), (N'products', N'created_at'),
    (N'users', N'created_at'), (N'orders', N'created_at'), (N'carts', N'updated_at');

DECLARE @table sysname, @column sysname, @constraint sysname, @definition nvarchar(max), @sql nvarchar(max);
WHILE EXISTS (SELECT 1 FROM @columns)
BEGIN
    SELECT TOP (1) @table = table_name, @column = column_name FROM @columns;
    SELECT @constraint = NULL, @definition = NULL;
    SELECT @constraint = dc.name, @definition = dc.definition
    FROM sys.default_constraints AS dc
    JOIN sys.columns AS c ON c.object_id = dc.parent_object_id AND c.column_id = dc.parent_column_id
    WHERE c.object_id = OBJECT_ID(N'dbo.' + @table) AND c.name = @column;

    IF @definition LIKE N'%GETDATE()%'
    BEGIN
        SET @sql = N'UPDATE dbo.' + QUOTENAME(@table) + N' SET ' + QUOTENAME(@column)
            + N' = CAST(' + QUOTENAME(@column)
            + N' AT TIME ZONE @source AT TIME ZONE ''UTC'' AS datetime2(3));'
            + N' ALTER TABLE dbo.' + QUOTENAME(@table) + N' DROP CONSTRAINT ' + QUOTENAME(@constraint) + N';'
            + N' ALTER TABLE dbo.' + QUOTENAME(@table) + N' ALTER COLUMN ' + QUOTENAME(@column)
            + N' datetime2(3) NULL;'
            + N' ALTER TABLE dbo.' + QUOTENAME(@table) + N' ADD CONSTRAINT '
            + QUOTENAME(N'df_' + @table + N'_' + @column + N'_utc')
            + N' DEFAULT SYSUTCDATETIME() FOR ' + QUOTENAME(@column) + N';';
        EXEC sys.sp_executesql @sql, N'@source sysname', @source = @source_time_zone;
    END
    ELSE IF @definition IS NULL OR @definition NOT LIKE N'%SYSUTCDATETIME()%'
        THROW 50013, N'Unexpected timestamp default. Check the schema before migrating.', 1;

    DELETE FROM @columns WHERE table_name = @table AND column_name = @column;
END;

COMMIT TRANSACTION;
