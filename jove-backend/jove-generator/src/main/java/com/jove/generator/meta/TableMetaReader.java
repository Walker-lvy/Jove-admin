package com.jove.generator.meta;

import com.jove.generator.config.ProjectConfig;
import com.jove.generator.config.TableConfig;
import com.jove.generator.engine.NamingStrategy;
import com.jove.generator.engine.TypeMapper;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class TableMetaReader {

    private static final Set<String> SYSTEM_PREFIXES = Set.of(
            "qrtz_", "act_", "gen_"
    );

    private final DataSource dataSource;

    public TableMetaReader(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public GenTable read(ProjectConfig project, TableConfig tc) throws SQLException {
        GenTable table = new GenTable();
        table.setTableName(tc.getTableName());
        table.setTableComment(tc.getTableComment() == null ? "" : tc.getTableComment());
        table.setModuleName(tc.resolveModule(project.getModuleName()));
        table.setBusinessName(tc.resolveBusinessName());
        table.setFunctionName(tc.getFunctionName() == null ? "" : tc.getFunctionName());
        table.setAuthor(project.getAuthor());
        table.setPackageName(project.getPackageName());
        table.setBasePackage(project.getPackageName() + "." + table.getModuleName());
        table.setCreateTime(LocalDateTime.now().toString().substring(0, 10));
        table.setClassName(NamingStrategy.tableToClassName(tc.getTableName()));
        table.setClassNameLower(Character.toLowerCase(table.getClassName().charAt(0))
                + table.getClassName().substring(1));

        List<GenTableColumn> all = readColumns(tc.getTableName());
        Set<String> skip = tc.getSkipColumns().stream().collect(Collectors.toSet());
        all.removeIf(c -> skip.contains(c.getColumnName()));

        for (GenTableColumn c : all) {
            c.setJavaField(NamingStrategy.columnToField(c.getColumnName()));
            c.setJavaType(TypeMapper.toJavaType(c.getDataType(), c.getLength()));
            c.setRequired(!c.isNullable() && !c.isPk());
        }

        table.setColumns(all);
        table.setPrimaryKey(all.stream()
                .filter(GenTableColumn::isPk)
                .findFirst()
                .orElse(null));

        table.setFormColumns(filterByNames(all, tc.getFormColumns()));
        table.setQueryColumns(filterByNames(all, tc.getQueryColumns()));

        return table;
    }

    private List<GenTableColumn> filterByNames(List<GenTableColumn> all, List<String> names) {
        if (names == null || names.isEmpty()) {
            return all.stream()
                    .filter(c -> !c.isPk())
                    .sorted(Comparator.comparing(GenTableColumn::getColumnName))
                    .collect(Collectors.toList());
        }
        return all.stream()
                .filter(c -> names.contains(c.getColumnName()))
                .sorted(Comparator.comparing(c -> names.indexOf(c.getColumnName())))
                .collect(Collectors.toList());
    }

    private List<GenTableColumn> readColumns(String tableName) throws SQLException {
        String sql = "SELECT column_name, column_comment, column_type, data_type, " +
                "is_nullable, column_key, extra, character_maximum_length " +
                "FROM information_schema.columns " +
                "WHERE table_schema = DATABASE() AND table_name = ? " +
                "ORDER BY ordinal_position";
        List<GenTableColumn> list = new ArrayList<>();
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tableName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    GenTableColumn col = new GenTableColumn();
                    col.setColumnName(rs.getString("column_name"));
                    col.setColumnComment(rs.getString("column_comment"));
                    col.setColumnType(rs.getString("column_type"));
                    col.setDataType(rs.getString("data_type"));
                    col.setNullable("YES".equalsIgnoreCase(rs.getString("is_nullable")));
                    col.setPk("PRI".equalsIgnoreCase(rs.getString("column_key")));
                    col.setIncrement(rs.getString("extra") != null
                            && rs.getString("extra").toLowerCase().contains("auto_increment"));
                    int len = rs.getInt("character_maximum_length");
                    col.setLength(rs.wasNull() ? 0 : len);
                    list.add(col);
                }
            }
        }
        if (list.isEmpty()) {
            throw new SQLException("Table not found in current database: " + tableName);
        }
        return list;
    }

    public List<String> listBusinessTables() throws SQLException {
        String sql = "SELECT table_name FROM information_schema.tables " +
                "WHERE table_schema = DATABASE() AND table_type = 'BASE TABLE'";
        List<String> result = new ArrayList<>();
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String name = rs.getString(1);
                boolean skip = SYSTEM_PREFIXES.stream().anyMatch(name::startsWith);
                if (!skip) result.add(name);
            }
        }
        return result;
    }
}
