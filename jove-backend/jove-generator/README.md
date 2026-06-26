# jove-generator 使用说明

Jove 后端代码生成器,作为 Maven 插件运行。从数据库表结构一键生成 10 个标准 CRUD 文件,生成代码不进生产 jar。

---

## 1. 一次性安装

`jove-generator` 是独立 Maven 模块,**不进**默认 profile。首次使用需要显式 `-P generator` 编译并安装到本地仓库:

```bash
cd jove-backend
mvn -P generator clean install -DskipTests
```

输出:
```
[INFO] Jove Generator ........................... SUCCESS
[INFO] Installing jove-generator-1.0.0.jar to ~/.m2/repository/com/jove/jove-generator/1.0.0/
```

安装一次即可,后续直接调用。

---

## 2. 调用方式

所有命令都在 `jove-backend/jove-generator` 目录下执行:

```bash
cd jove-generator
```

### 2.1 全量生成(按 XML 配置)

```bash
mvn com.jove:jove-generator:1.0.0:generate
```

### 2.2 指定配置文件

```bash
mvn com.jove:jove-generator:1.0.0:generate -Dconfig=src/main/resources/generator-demo.xml
```

### 2.3 预览模式(只打印,不写盘)

```bash
mvn com.jove:jove-generator:1.0.0:generate -DdryRun=true
```

### 2.4 过滤单张表

```bash
mvn com.jove:jove-generator:1.0.0:generate -Dtables=sys_user
```

多个表用逗号:
```bash
-Dtables=sys_user,sys_role,sys_dept
```

### 2.5 组合使用

```bash
mvn com.jove:jove-generator:1.0.0:generate \
  -Dconfig=src/main/resources/generator-demo.xml \
  -Dtables=sys_user \
  -DdryRun=true
```

---

## 3. 输出文件

每张表生成 10 个文件,自动跳过已存在的:

| 文件 | 路径模板 | 说明 |
|------|---------|------|
| Entity | `jove-{module}/src/main/java/{packagePath}/{module}/domain/entity/{ClassName}.java` | 继承 `BasePO`,`@TableName` |
| Query | `jove-{module}/src/main/java/{packagePath}/{module}/domain/dto/query/{ClassName}Query.java` | 列表查询条件,继承 `PageQuery` |
| Form | `jove-{module}/src/main/java/{packagePath}/{module}/domain/dto/form/{ClassName}Form.java` | 新增/修改表单,`@NotBlank` 校验 |
| ListVo | `jove-{module}/src/main/java/{packagePath}/{module}/domain/vo/list/{ClassName}ListVo.java` | 列表行展示 |
| DetailVo | `jove-{module}/src/main/java/{packagePath}/{module}/domain/vo/detail/{ClassName}DetailVo.java` | 详情展示 |
| Mapper | `jove-{module}/src/main/java/{packagePath}/{module}/mapper/{ClassName}Mapper.java` | `BaseMapper<Entity>` |
| Mapper.xml | `jove-{module}/src/main/resources/mapper/{module}/{ClassName}Mapper.xml` | 空骨架 |
| Service | `jove-{module}/src/main/java/{packagePath}/{module}/service/I{ClassName}Service.java` | `IService<Entity>` |
| ServiceImpl | `jove-{module}/src/main/java/{packagePath}/{module}/service/impl/{ClassName}ServiceImpl.java` | `ServiceImpl<Mapper, Entity>` |
| Controller | `jove-{module}/src/main/java/{packagePath}/{module}/controller/{ClassName}Controller.java` | 5 个标准 CRUD 接口 + `@PreAuthorize` |

`{ClassName}` 来自 `NamingStrategy.tableToClassName`:`sys_user` → `SysUser`。
`{packagePath}` 是 `com.jove` 的路径形式 `com/jove`。
模块按 XML 中 `<module>` 节点决定,默认用 `<project><moduleName>`。

---

## 4. XML 配置规范

XML 放在 `jove-generator/src/main/resources/` 下,文件名任意,运行时通过 `-Dconfig=...` 指定。

### 4.1 完整结构

```xml
<?xml version="1.0" encoding="UTF-8"?>
<generator>
    <project>
        <name>jove-admin</name>
        <basePath>../</basePath>
        <author>jove</author>
        <packageName>com.jove</packageName>
        <moduleName>system</moduleName>
    </project>

    <datasource>
        <url>jdbc:mysql://localhost:3306/jove?...</url>
        <username>root</username>
        <password>your_password</password>
    </datasource>

    <tables>
        <table tableName="sys_user" tplCategory="crud" businessName="user">
            <functionName>用户管理</functionName>
            <tableComment>用户信息表</tableComment>

            <skipColumns>
                <column>create_by</column>
                <column>create_time</column>
                <column>update_by</column>
                <column>update_time</column>
            </skipColumns>

            <formColumns>
                <column>username</column>
                <column>nickname</column>
                <column>email</column>
                <column>phone</column>
                <column>status</column>
            </formColumns>

            <queryColumns>
                <column>username</column>
                <column>status</column>
            </queryColumns>
        </table>
    </tables>
</generator>
```

### 4.2 `<project>` 节点

| 字段 | 必填 | 说明 |
|------|------|------|
| `name` | 是 | 工程名(目前仅占位,无实际作用) |
| `basePath` | 是 | 相对 `jove-generator/` 的路径前缀,默认 `../`(指 `jove-backend/`) |
| `author` | 否 | 生成代码 `@author` 标签,默认 `jove` |
| `packageName` | 是 | 包根,默认 `com.jove` |
| `moduleName` | 是 | 默认模块名,表级可覆盖 |

### 4.3 `<datasource>` 节点

| 字段 | 必填 | 说明 |
|------|------|------|
| `url` | 是 | JDBC URL(插件会自动追加 `allowPublicKeyRetrieval=true&useSSL=false` 以兼容 MySQL 8) |
| `username` | 是 | |
| `password` | 是 | |
| `driver` | 否 | 默认 `com.mysql.cj.jdbc.Driver` |

### 4.4 `<tables>` 节点

每个 `<table>` 子节点对应一张数据库表:

| 字段 | 必填 | 说明 |
|------|------|------|
| `tableName` | 是 | 数据库表名,如 `sys_user` |
| `tplCategory` | 否 | 模板分类,目前仅 `crud`(默认值) |
| `businessName` | 否 | 业务名(短),如 `user`。若未填,自动从 `tableName` 推导出驼峰形式 |
| `module` 属性 | 否 | 覆盖 `<project><moduleName>`,写到其他模块时使用 |
| `<functionName>` | 否 | 中文功能名,如 `用户管理` |
| `<tableComment>` | 否 | 表注释,空则从数据库 `information_schema.tables` 读 |
| `<skipColumns>` | 否 | 显式跳过的列(永不生成到任何文件) |
| `<formColumns>` | 否 | 表单字段。空 = 全部非主键字段 |
| `<queryColumns>` | 否 | 查询条件字段。空 = 全部非主键字段 |

**`<formColumns>` / `<queryColumns>` 顺序**:XML 中的顺序就是生成字段的顺序。

### 4.5 字段过滤规则

| 行为 | 说明 |
|------|------|
| 主键列(`PRI`) | 不进 Form / Query,但进 ListVo / DetailVo |
| 自增主键 | Entity 中标记 `@TableId(type = IdType.AUTO)`,**仍进** ListVo / DetailVo(因业务展示需要) |
| `<skipColumns>` | 任何列只要列名命中,**所有** 10 个文件都不包含此字段(彻底剔除) |
| `<formColumns>` 为空 | Form / ListVo 字段 = 全部非主键列 |
| `<queryColumns>` 为空 | Query 字段 = 全部非主键列 |

---

## 5. 命名规则

| 输入 | 输出 | 规则 |
|------|------|------|
| 表名 `sys_user` | 类名 `SysUser` | 下划线分词,首字母大写,**`sys_` 前缀保留** |
| 表名 `user` | 类名 `User` | 同上 |
| 列名 `user_name` | 字段 `userName` | 下划线分词,**首段小写** |
| 列名 `nickname` | 字段 `nickname` | 单段不动 |
| `businessName` 未填 | 从表名推导 | `sys_user` → `user`(驼峰) |

---

## 6. 类型映射(MySQL → Java)

| MySQL 类型 | Java 类型 | 备注 |
|-----------|-----------|------|
| `tinyint(1)` | `Boolean` | 长度=1 视为布尔 |
| `tinyint`, `smallint`, `int` | `Integer` | |
| `bigint` | `Long` | |
| `float`, `double` | `Float` / `Double` | |
| `decimal`, `numeric` | `BigDecimal` | |
| `char`, `varchar`, `text` 系 | `String` | |
| `date` | `LocalDate` | |
| `datetime`, `timestamp` | `LocalDateTime` | 自动加 `@JsonFormat` |
| `time` | `LocalTime` | |
| `json` | `String` | |
| `bit`, `boolean` | `Boolean` | |
| 其他 | `String` | 兜底 |

---

## 7. 存在性策略

| 场景 | 行为 | 日志级别 |
|------|------|----------|
| 目标文件不存在 | 创建 | `[INFO] [GEN]  /abs/path/...` |
| 目标文件已存在 | **跳过,不动** | `[WARNING] [SKIP] /abs/path/... (already exists)` |
| 目标目录不存在 | 自动 `mkdirs` | 静默 |
| 数据库无该表 | 跳过该表 | `[ERROR] [ERR] table not found: sys_xxx` |
| `dryRun=true` | 全部按 [DRY] 打印,无写盘 | `[INFO] [DRY]  /abs/path/...` |

**没有 force / overwrite 选项**。需要重新生成时,`git rm` 目标文件后重跑插件。

---

## 8. 完整示例流程

### 8.1 准备新表

```sql
CREATE TABLE biz_product (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL COMMENT '产品名称',
    code        VARCHAR(50)  NOT NULL COMMENT '产品编码',
    price       DECIMAL(10,2)         COMMENT '价格',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态',
    remark      VARCHAR(500)          COMMENT '备注',
    create_by   VARCHAR(50)           COMMENT '创建者',
    create_time DATETIME               COMMENT '创建时间',
    update_by   VARCHAR(50)           COMMENT '更新者',
    update_time DATETIME               COMMENT '更新时间'
) COMMENT '产品表';
```

### 8.2 写 XML

新建 `jove-generator/src/main/resources/generator-product.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<generator>
    <project>
        <name>jove-admin</name>
        <basePath>../</basePath>
        <author>jove</author>
        <packageName>com.jove</packageName>
        <moduleName>system</moduleName>
    </project>

    <datasource>
        <url>jdbc:mysql://localhost:3306/jove?useUnicode=true&amp;characterEncoding=utf8&amp;useSSL=false&amp;serverTimezone=GMT%2B8</url>
        <username>root</username>
        <password>your_password</password>
    </datasource>

    <tables>
        <table tableName="biz_product" businessName="product">
            <functionName>产品管理</functionName>
            <tableComment>产品表</tableComment>
            <skipColumns>
                <column>create_by</column>
                <column>create_time</column>
                <column>update_by</column>
                <column>update_time</column>
            </skipColumns>
            <queryColumns>
                <column>name</column>
                <column>code</column>
                <column>status</column>
            </queryColumns>
        </table>
    </tables>
</generator>
```

### 8.3 跑生成

```bash
cd jove-generator

# 预览
mvn com.jove:jove-generator:1.0.0:generate \
  -Dconfig=src/main/resources/generator-product.xml \
  -DdryRun=true

# 实际生成
mvn com.jove:jove-generator:1.0.0:generate \
  -Dconfig=src/main/resources/generator-product.xml
```

### 8.4 验证产物

```bash
find /e/Jove-admin/jove-backend/jove-system/src/main/java/com/jove/system \
  -name "BizProduct*" -o -name "IBizProduct*"
```

期望输出 10 个文件(Entity / Query / Form / ListVo / DetailVo / Mapper / Service / ServiceImpl / Controller / Mapper.xml)。

### 8.5 业务实现

生成代码已包含标准 CRUD,业务定制在 `SysProductServiceImpl` 扩展即可:

```java
@Override
public PageResult<ProductDetailVo> list(ProductQuery query) {
    // 自动生成的 queryColumns 已在 wrapper 中生效
    // 这里可以加业务过滤、关联查询等
    return super.list(query);
}
```

### 8.6 编译验证

```bash
cd /e/Jove-admin/jove-backend
mvn clean package -DskipTests
```

如果默认 profile 报错(比如表里有未映射的列类型),需要根据报错调整 XML 字段或表结构。

---

## 9. 与生产构建的关系

| 场景 | 命令 | jove-generator 是否参与 |
|------|------|------------------------|
| 日常后端开发 | `mvn clean package` | ❌ 默认 profile 不含 |
| 启动本地服务 | `mvn spring-boot:run -pl jove-admin -am` | ❌ 同上 |
| 跑代码生成 | `mvn com.jove:jove-generator:1.0.0:generate` | ✅ |
| 安装 generator | `mvn -P generator clean install` | ✅ |
| 生产 jar 体积 | 72 MB | 不含 generator(节省 ~2 MB) |

`jove-admin-1.0.0.jar` 内 `com/jove/generator` 包下 **0 个 class**,已验证:
```bash
unzip -l jove-admin/target/jove-admin-1.0.0.jar | grep jove/generator
# (空输出)
```

---

## 10. 常见问题

### 10.1 提示 `No plugin found for prefix 'jove-generator'`

未执行安装步骤。运行:
```bash
cd /e/Jove-admin/jove-backend
mvn -P generator clean install -DskipTests
```

### 10.2 提示 `Public Key Retrieval is not allowed`

MySQL 8 加密握手问题。插件已自动追加 `allowPublicKeyRetrieval=true`,如仍报错,检查 URL 拼写,或显式在 `<url>` 节点加 `&allowPublicKeyRetrieval=true`。

### 10.3 提示 `Access denied for user`

`<datasource><password>` 写错,或 MySQL 用户权限不足。

### 10.4 提示 `Table not found in current database`

数据库 URL 没指定 schema(没 `?databaseName=jove` 或 `DATABASE()` 指向其他库),或表名拼写错误。

### 10.5 生成代码编译失败

最常见原因:模板里没 import `java.time.LocalDateTime` / `LocalDate`。当前模板已通过 `$hasLocalDate` / `$hasLocalDateOnly` 条件处理,如果业务用了非标 MySQL 类型(TypeMapper 兜底为 `String`),需要手动调整。

### 10.6 想覆盖已存在文件

不支持。需要先 `git rm` 目标文件,再跑插件。

### 10.7 想加前端 Vue 页面

当前版本**只生成后端 9 个 Java + 1 个 XML**。前端页面需要在前端工程里手写(或另外写 generator 模板)。

### 10.8 想加关联表 / 多表 join

当前版本**只生成单表 CRUD**。关联表通过手写 `@TableField(exist=false)` 字段 + `Service` 注入其他 Service 实现。
