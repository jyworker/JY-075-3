# 实现通用 TLV 编码工具类

> **Workspace:** /home/jiangyong/ws/bytedance/solo0601/JY-075/JY-075-3

---

**User**

实现一个通用 TLV 编码工具类，支持将任意 Tag-Length-Value 三元组序列化为 MPM 格式字符串（tag 2 位数字、length 2 位数字、value 任意字符串），同时提供反序列化方法，从 TLV 字符串中提取 tag、length 和 value，并编写边界场景的单元测试。

**Assistant**

我来帮你实现这个 TLV 编码工具类。首先让我探索一下项目结构，了解项目的技术栈和代码规范。

这是一个 Java 项目，已经有 TLV 相关的代码。让我先查看现有的相关文件，了解项目的代码风格和现有 TLV 实现。



现在让我查看一下现有的测试文件，了解测试风格和约定。




好的，我已经了解了项目结构。这是一个 Java Maven 项目，已经有 `TLVUtils` 类但功能不够完善。现在让我规划一下任务并实现：







现在让我增强 `TLVUtils` 工具类，添加完整的序列化、反序列化和验证功能：


现在让我编写完整的边界场景单元测试：




现在让我运行测试验证实现：






测试通过了！让我也运行一下完整的测试套件，确保修改不会破坏其他功能：








所有测试都通过了！让我运行诊断工具确保没有类型或编译问题：









已完成通用 TLV 编码工具类的实现。以下是详细说明：

## 实现内容

### 1. 核心工具类 [TLVUtils.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-075/JY-075-3/src/main/java/com/emv/qrcode/core/utils/TLVUtils.java)

在原有基础上增强了以下功能：

**序列化方法（Encode）：**
- `encode(String tag, String value)` — 将 tag-value 对序列化为 MPM 格式字符串（TTLLVVV...）
- `encode(TLV<String, String> tlv)` — 支持从 TLV 对象序列化
- 自动零填充长度字段，空值返回空字符串

**反序列化方法（Decode）：**
- `decode(String source)` / `decode(String source, Integer from)` — 解析为 `TLVItem` 内部类（包含 tag、length、value）
- `decodeAsTagLengthString(...)` — 直接解析为 `TagLengthString` 领域对象
- `nextPosition(String source, Integer from)` — 获取下一个 TLV 的起始位置，便于迭代多个 TLV

**验证方法：**
- `isValidTag(String tag)` — 验证 tag 是否为 2 位数字
- `isValidValue(String value)` — 验证 value 长度不超过 99
- `isValidTLV(String source)` — 完整验证 TLV 字符串格式

**边界检查：**
- 所有方法均添加了 null 检查、索引越界检查、长度不足检查
- tag/length 格式校验（必须是数字）
- value 最大长度限制（99 字符）

### 2. 单元测试 [TLVUtilsTest.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-075/JY-075-3/src/test/java/com/emv/qrcode/core/utils/TLVUtilsTest.java)

共编写 **32 个测试用例**，覆盖以下边界场景：

| 分类 | 场景 |
|------|------|
| Tag 边界 | "00"、"99"、索引越界、负数索引、空字符串、null |
| Length 边界 | 长度 0、长度 99、非数字长度、源字符串太短 |
| Value 边界 | 空值、单字符、超长（100字符）、声明长度与实际不符 |
| Encode 边界 | 零填充、空/ null value、超长 value、非法 tag、null TLV |
| Decode 边界 | 偏移解析、多 TLV 连续迭代、特殊字符（中文+符号） |
| 验证方法 | 合法/非法 tag、value、TLV 完整格式 |
| 集成 | 编码→解码往返一致性测试、多 TLV 迭代解析 |

### 使用示例

```java
// 序列化
String encoded = TLVUtils.encode("01", "hello"); // "0105hello"

// 反序列化
TLVUtils.TLVItem item = TLVUtils.decode("0105hello");
item.getTag();    // "01"
item.getLength(); // 5
item.getValue();  // "hello"

// 迭代多个 TLV
String source = "0102ab0203cde";
int pos = 0;
while (pos < source.length()) {
    TLVUtils.TLVItem item = TLVUtils.decode(source, pos);
    // 处理 item
    pos = TLVUtils.nextPosition(source, pos);
}
```

所有测试均通过，无编译错误。

---

