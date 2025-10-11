# Database Migrations Guide

This application uses **Liquibase** for database schema management and migrations.

## Why Liquibase?

- **Version Control**: Database changes are tracked in version control
- **Reproducible**: Same migrations produce same results across environments
- **Automated**: Migrations run automatically on application startup
- **Reversible**: Support for rollback operations
- **Database Independent**: Works with PostgreSQL, H2, MySQL, and others

## Migration Structure

```
backend/src/main/resources/db/changelog/
├── db.changelog-master.yaml        # Master changelog file
└── changes/
    └── 01-initial-schema.yaml      # Initial database schema
```

## How It Works

1. **On Application Startup**: Liquibase checks which migrations have been applied
2. **Applies New Changes**: Only new migrations are executed
3. **Tracks History**: Records are kept in `databasechangelog` table
4. **Validates Schema**: Hibernate validates entities match the database schema

## Configuration

### application.yml

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: validate  # Validates schema without changes
  
  liquibase:
    change-log: classpath:db/changelog/db.changelog-master.yaml
    enabled: true
```

### Hibernate Modes

- **Development**: `validate` - Ensures schema matches entities
- **Testing**: `create-drop` - Creates fresh schema for each test
- **Production**: `validate` - No automatic schema changes

## Creating New Migrations

### Step 1: Create a New Changeset File

Create a new YAML file in `backend/src/main/resources/db/changelog/changes/`:

```yaml
# Example: 02-add-user-table.yaml
databaseChangeLog:
  - changeSet:
      id: 2
      author: your-name
      changes:
        - createTable:
            tableName: users
            columns:
              - column:
                  name: id
                  type: bigserial
                  autoIncrement: true
                  constraints:
                    primaryKey: true
                    nullable: false
              - column:
                  name: username
                  type: varchar(255)
                  constraints:
                    nullable: false
                    unique: true
              - column:
                  name: email
                  type: varchar(255)
                  constraints:
                    nullable: false
```

### Step 2: Add to Master Changelog

Update `db.changelog-master.yaml`:

```yaml
databaseChangeLog:
  - include:
      file: db/changelog/changes/01-initial-schema.yaml
  - include:
      file: db/changelog/changes/02-add-user-table.yaml
```

### Step 3: Restart Application

Liquibase will automatically detect and apply the new migration.

## Common Operations

### Adding a Column

```yaml
- changeSet:
    id: 3
    author: your-name
    changes:
      - addColumn:
          tableName: travel_groups
          columns:
            - column:
                name: owner_email
                type: varchar(255)
```

### Creating an Index

```yaml
- changeSet:
    id: 4
    author: your-name
    changes:
      - createIndex:
          indexName: idx_travelers_email
          tableName: travelers
          columns:
            - column:
                name: email
```

### Adding a Foreign Key

```yaml
- changeSet:
    id: 5
    author: your-name
    changes:
      - addForeignKeyConstraint:
          baseTableName: users
          baseColumnNames: travel_group_id
          referencedTableName: travel_groups
          referencedColumnNames: id
          constraintName: fk_users_travel_group
```

### Modifying Data

```yaml
- changeSet:
    id: 6
    author: your-name
    changes:
      - update:
          tableName: travel_groups
          columns:
            - column:
                name: description
                value: "Updated description"
          where: "id = 1"
```

## Rollback Support

Liquibase supports rollback for most operations:

### Manual Rollback Command

```bash
# Rollback last changeset
mvn liquibase:rollback -Dliquibase.rollbackCount=1

# Rollback to specific tag
mvn liquibase:rollback -Dliquibase.rollbackTag=version-1.0
```

### Adding Rollback Instructions

```yaml
- changeSet:
    id: 7
    author: your-name
    changes:
      - addColumn:
          tableName: travels
          columns:
            - column:
                name: budget
                type: decimal(10,2)
    rollback:
      - dropColumn:
          tableName: travels
          columnName: budget
```

## Best Practices

1. **One Change Per Changeset**: Keep changesets focused and atomic
2. **Never Modify Applied Changesets**: Always create new changesets for changes
3. **Use Descriptive IDs**: Use sequential numbers or timestamps
4. **Test Migrations**: Test on a copy of production data before deploying
5. **Document Changes**: Add comments explaining why changes were made
6. **Review Before Commit**: Ensure migrations are correct before pushing

## Viewing Migration Status

### Check Applied Migrations

```bash
# Connect to PostgreSQL
docker exec -it travel-manager-postgres psql -U traveluser -d travelmanager

# View applied migrations
SELECT id, author, filename, dateexecuted FROM databasechangelog ORDER BY dateexecuted;
```

### Check Current Schema

```bash
# List all tables
\dt

# Describe a table
\d table_name
```

## Troubleshooting

### Migration Fails to Apply

1. Check the error message in application logs
2. Verify SQL syntax in the changeset
3. Ensure database user has proper permissions
4. Check for conflicting schema changes

### Checksum Validation Failed

If you see "Checksum validation failed" error:

```bash
# Clear checksums (use with caution!)
docker exec travel-manager-postgres psql -U traveluser -d travelmanager \
  -c "UPDATE databasechangelog SET md5sum = null WHERE id = 'changeset-id';"
```

### Force Unlock

If migration is stuck:

```bash
docker exec travel-manager-postgres psql -U traveluser -d travelmanager \
  -c "UPDATE databasechangeloglock SET locked = false;"
```

## Production Deployment

### Pre-Deployment Checklist

- [ ] Test migrations on staging environment
- [ ] Backup production database
- [ ] Review all new changesets
- [ ] Verify rollback procedures
- [ ] Check for long-running migrations

### Deployment Steps

1. **Backup Database**: Always backup before deploying
2. **Deploy Application**: Migrations run automatically on startup
3. **Monitor Logs**: Watch for migration errors
4. **Verify Schema**: Check that changes were applied correctly
5. **Test Application**: Ensure application works with new schema

### Zero-Downtime Deployments

For zero-downtime deployments:

1. Make schema changes backward compatible
2. Deploy in multiple phases:
   - Phase 1: Add new columns/tables
   - Phase 2: Update application code
   - Phase 3: Remove old columns/tables

## Additional Resources

- [Liquibase Documentation](https://docs.liquibase.com/)
- [Spring Boot Liquibase Integration](https://docs.spring.io/spring-boot/docs/current/reference/html/howto.html#howto.data-initialization.migration-tool.liquibase)
- [Liquibase Best Practices](https://www.liquibase.org/get-started/best-practices)
