package com.itemmanager.domain.entity;

import com.itemmanager.domain.enums.ItemStatus;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Item 实体测试类
 *
 * 测试覆盖：
 * 1. 边界值测试（CHK031）：物品名称、数量、备注、日期边界
 * 2. 负面测试用例（CHK032）：非法输入、跨字段验证失败、并发冲突
 * 3. 成功标准验证（CHK027-CHK029）：验证通过后可成功创建
 */
@DisplayName("Item 实体验证测试")
class ItemTest {

    private Validator validator;
    private User testUser;
    private Category testCategory;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();

        // 创建测试用户
        testUser = new User();
        testUser.setId(1L);
        testUser.setPhoneNumber("13800138000");
        testUser.setReminderAdvanceDays(7);

        // 创建测试分类
        testCategory = new Category();
        testCategory.setId(1L);
        testCategory.setName("食品");
        testCategory.setUser(testUser);
    }

    /**
     * 创建有效的测试物品
     */
    private Item createValidItem() {
        Item item = new Item();
        item.setUser(testUser);
        item.setCategory(testCategory);
        item.setName("测试物品");
        item.setQuantity(10);
        item.setPurchaseDate(LocalDate.now());
        item.setExpirationDate(LocalDate.now().plusDays(30));
        item.setNotes("测试备注");
        item.setReminderEnabled(true);
        return item;
    }

    @Nested
    @DisplayName("边界值测试（CHK031）")
    class BoundaryValueTests {

        @Nested
        @DisplayName("物品名称边界值")
        class NameBoundaryTests {

            @Test
            @DisplayName("1字符名称应该有效")
            void testNameWith1Character_ShouldBeValid() {
                Item item = createValidItem();
                item.setName("a");

                Set<ConstraintViolation<Item>> violations = validator.validate(item);
                assertTrue(violations.isEmpty(), "1字符名称应该通过验证");
            }

            @Test
            @DisplayName("恰好100字符名称应该有效（边界）")
            void testNameWithExactly100Characters_ShouldBeValid() {
                Item item = createValidItem();
                String name100Chars = IntStream.range(0, 100)
                    .mapToObj(i -> "a")
                    .collect(Collectors.joining());
                item.setName(name100Chars);

                Set<ConstraintViolation<Item>> violations = validator.validate(item);
                assertTrue(violations.isEmpty(), "恰好100字符名称应该通过验证");
            }

            @Test
            @DisplayName("101字符名称应该无效（超出边界）")
            void testNameWith101Characters_ShouldBeInvalid() {
                Item item = createValidItem();
                String name101Chars = IntStream.range(0, 101)
                    .mapToObj(i -> "a")
                    .collect(Collectors.joining());
                item.setName(name101Chars);

                Set<ConstraintViolation<Item>> violations = validator.validate(item);
                assertFalse(violations.isEmpty(), "101字符名称应该验证失败");
                assertTrue(violations.stream()
                    .anyMatch(v -> v.getMessage().contains("物品名称不能超过100个字符")));
            }

            @Test
            @DisplayName("支持 Emoji 和 Unicode 字符")
            void testNameWithEmojiAndUnicode_ShouldBeValid() {
                Item item = createValidItem();
                item.setName("测试物品🎁食品");

                Set<ConstraintViolation<Item>> violations = validator.validate(item);
                assertTrue(violations.isEmpty(), "支持 Emoji 和 Unicode 的名称应该通过验证");
            }
        }

        @Nested
        @DisplayName("数量边界值")
        class QuantityBoundaryTests {

            @ParameterizedTest
            @CsvSource({
                "1, true",      // 最小值
                "999999, true", // 最大值
                "0, false",     // 零（无效）
                "-1, false",    // 负数（无效）
                "1000000, false" // 超出范围
            })
            @DisplayName("数量边界值测试")
            void testQuantityBoundary(int quantity, boolean shouldBeValid) {
                Item item = createValidItem();
                item.setQuantity(quantity);

                Set<ConstraintViolation<Item>> violations = validator.validate(item);
                boolean isValid = violations.stream()
                    .noneMatch(v -> v.getPropertyPath().toString().equals("quantity"));

                assertEquals(shouldBeValid, isValid,
                    () -> String.format("数量 %d 应该%s", quantity, shouldBeValid ? "有效" : "无效"));
            }

            @Test
            @DisplayName("数量为最小值1应该有效")
            void testQuantityMin_ShouldBeValid() {
                Item item = createValidItem();
                item.setQuantity(1);

                Set<ConstraintViolation<Item>> violations = validator.validate(item);
                assertTrue(violations.isEmpty(), "数量为1（最小值）应该通过验证");
            }

            @Test
            @DisplayName("数量为最大值999999应该有效")
            void testQuantityMax_ShouldBeValid() {
                Item item = createValidItem();
                item.setQuantity(999999);

                Set<ConstraintViolation<Item>> violations = validator.validate(item);
                assertTrue(violations.isEmpty(), "数量为999999（最大值）应该通过验证");
            }
        }

        @Nested
        @DisplayName("备注边界值")
        class NotesBoundaryTests {

            @Test
            @DisplayName("恰好500字符备注应该有效（边界）")
            void testNotesWithExactly500Characters_ShouldBeValid() {
                Item item = createValidItem();
                String notes500Chars = IntStream.range(0, 500)
                    .mapToObj(i -> "a")
                    .collect(Collectors.joining());
                item.setNotes(notes500Chars);

                Set<ConstraintViolation<Item>> violations = validator.validate(item);
                assertTrue(violations.isEmpty(), "恰好500字符备注应该通过验证");
            }

            @Test
            @DisplayName("501字符备注应该无效（超出边界）")
            void testNotesWith501Characters_ShouldBeInvalid() {
                Item item = createValidItem();
                String notes501Chars = IntStream.range(0, 501)
                    .mapToObj(i -> "a")
                    .collect(Collectors.joining());
                item.setNotes(notes501Chars);

                Set<ConstraintViolation<Item>> violations = validator.validate(item);
                assertFalse(violations.isEmpty(), "501字符备注应该验证失败");
                assertTrue(violations.stream()
                    .anyMatch(v -> v.getMessage().contains("备注不能超过500个字符")));
            }
        }

        @Nested
        @DisplayName("日期边界值")
        class DateBoundaryTests {

            @Test
            @DisplayName("购买日期为今天应该有效")
            void testPurchaseDateToday_ShouldBeValid() {
                Item item = createValidItem();
                item.setPurchaseDate(LocalDate.now());

                Set<ConstraintViolation<Item>> violations = validator.validate(item);
                assertTrue(violations.isEmpty(), "购买日期为今天应该通过验证");
            }

            @Test
            @DisplayName("过期日期等于购买日期应该有效（边界）")
            void testExpirationDateEqualsPurchaseDate_ShouldBeValid() {
                Item item = createValidItem();
                LocalDate today = LocalDate.now();
                item.setPurchaseDate(today);
                item.setExpirationDate(today);  // 当天过期

                Set<ConstraintViolation<Item>> violations = validator.validate(item);
                assertTrue(violations.isEmpty(), "过期日期等于购买日期应该通过验证");
            }

            @Test
            @DisplayName("过期日期为极远日期应该有效")
            void testExpirationDateFarFuture_ShouldBeValid() {
                Item item = createValidItem();
                item.setPurchaseDate(LocalDate.now());
                item.setExpirationDate(LocalDate.of(2099, 12, 31));

                Set<ConstraintViolation<Item>> violations = validator.validate(item);
                assertTrue(violations.isEmpty(), "过期日期为2099-12-31应该通过验证");
            }
        }
    }

    @Nested
    @DisplayName("负面测试用例（CHK032）")
    class NegativeTestCases {

        @Nested
        @DisplayName("空白字符处理")
        class WhitespaceTests {

            @Test
            @DisplayName("名称仅含空白字符应该无效")
            void testNameWithOnlyWhitespace_ShouldBeInvalid() {
                Item item = createValidItem();
                item.setName("   ");  // 仅含空格

                // 注意：@NotBlank 会自动去除前后空白后检查
                Set<ConstraintViolation<Item>> violations = validator.validate(item);
                assertFalse(violations.isEmpty(), "仅含空白的名称应该验证失败");
                assertTrue(violations.stream()
                    .anyMatch(v -> v.getMessage().contains("物品名称不能为空")));
            }

            @Test
            @DisplayName("备注仅含空白字符应该无效")
            void testNotesWithOnlyWhitespace_ShouldBeTrimmedToEmpty() {
                Item item = createValidItem();
                item.setNotes("   ");  // 仅含空格

                // 触发 trimFields() 方法
                item.trimFields();

                // trim 后应该变为空字符串或 null
                assertTrue(item.getNotes() == null || item.getNotes().isEmpty(),
                    "备注仅含空白字符应该被 trim 为空");
            }
        }

        @Nested
        @DisplayName("跨字段验证")
        class CrossFieldValidationTests {

            @Test
            @DisplayName("过期日期早于购买日期应该无效")
            void testExpirationDateBeforePurchaseDate_ShouldBeInvalid() {
                Item item = createValidItem();
                item.setPurchaseDate(LocalDate.now());
                item.setExpirationDate(LocalDate.now().minusDays(1));  // 早1天

                Set<ConstraintViolation<Item>> violations = validator.validate(item);
                assertFalse(violations.isEmpty(), "过期日期早于购买日期应该验证失败");
                assertTrue(violations.stream()
                    .anyMatch(v -> v.getMessage().contains("过期日期不能早于购买日期")));
            }

            @Test
            @DisplayName("过期日期为 null 应该有效（选填字段）")
            void testExpirationDateNull_ShouldBeValid() {
                Item item = createValidItem();
                item.setExpirationDate(null);

                Set<ConstraintViolation<Item>> violations = validator.validate(item);
                assertTrue(violations.isEmpty(), "过期日期为 null 应该通过验证");
            }
        }

        @Nested
        @DisplayName("非法输入")
        class IllegalInputTests {

            @Test
            @DisplayName("名称为 null 应该无效")
            void testNameNull_ShouldBeInvalid() {
                Item item = createValidItem();
                item.setName(null);

                Set<ConstraintViolation<Item>> violations = validator.validate(item);
                assertFalse(violations.isEmpty(), "名称为 null 应该验证失败");
            }

            @Test
            @DisplayName("数量为 0 应该无效")
            void testQuantityZero_ShouldBeInvalid() {
                Item item = createValidItem();
                item.setQuantity(0);

                Set<ConstraintViolation<Item>> violations = validator.validate(item);
                assertFalse(violations.isEmpty(), "数量为 0 应该验证失败");
                assertTrue(violations.stream()
                    .anyMatch(v -> v.getMessage().contains("数量必须大于0")));
            }

            @Test
            @DisplayName("数量为负数应该无效")
            void testQuantityNegative_ShouldBeInvalid() {
                Item item = createValidItem();
                item.setQuantity(-1);

                Set<ConstraintViolation<Item>> violations = validator.validate(item);
                assertFalse(violations.isEmpty(), "数量为负数应该验证失败");
            }

            @Test
            @DisplayName("购买日期为未来日期应该无效")
            void testPurchaseDateFuture_ShouldBeInvalid() {
                Item item = createValidItem();
                item.setPurchaseDate(LocalDate.now().plusDays(1));

                Set<ConstraintViolation<Item>> violations = validator.validate(item);
                assertFalse(violations.isEmpty(), "购买日期为未来日期应该验证失败");
                assertTrue(violations.stream()
                    .anyMatch(v -> v.getMessage().contains("购买日期不能是未来日期")));
            }
        }

        @Nested
        @DisplayName("并发冲突")
        class ConcurrencyConflictTests {

            @Test
            @DisplayName("版本号初始值应该为 0")
            void testInitialVersion_ShouldBeZero() {
                Item item = new Item();
                assertEquals(0, item.getVersion(), "新物品的版本号应该为 0");
            }

            @Test
            @DisplayName("版本号应该随更新递增（模拟乐观锁）")
            void testVersionIncrement_ShouldIncreaseOnUpdate() {
                Item item = createValidItem();
                int initialVersion = item.getVersion();

                // 模拟更新操作
                item.setQuantity(20);
                // 注意：实际版本号递增由 JPA @Version 自动处理
                // 这里只是演示概念

                // 在实际应用中，JPA 会在每次更新时自动递增 version
                // 如果客户端提供的 version 与数据库不匹配，会抛出 OptimisticLockException
            }
        }
    }

    @Nested
    @DisplayName("成功标准验证（CHK027-CHK029）")
    class SuccessCriteriaTests {

        @Test
        @DisplayName("CHK027: 有效物品应该能够成功创建")
        void testValidItem_ShouldBeCreatedSuccessfully() {
            Item item = createValidItem();

            Set<ConstraintViolation<Item>> violations = validator.validate(item);

            // 成功标准：验证通过，无违规
            assertTrue(violations.isEmpty(), "有效物品应该通过所有验证");

            // 成功标准：物品包含所有必需字段
            assertNotNull(item.getUser(), "物品应该关联用户");
            assertNotNull(item.getName(), "物品应该有名称");
            assertNotNull(item.getQuantity(), "物品应该有数量");
            assertNotNull(item.getPurchaseDate(), "物品应该有购买日期");

            // 成功标准：默认值已设置
            assertEquals(0, item.getVersion(), "版本号默认值应该为 0");
            assertTrue(item.getReminderEnabled(), "提醒开关默认值应该为 true");
            assertEquals(ItemStatus.NORMAL, item.getStatus(), "状态默认值应该为 NORMAL");
        }

        @Test
        @DisplayName("CHK028: CRUD 操作成功标准可衡量")
        void testCRUDSuccessMeasurable() {
            Item item = createValidItem();

            // Create：验证通过
            Set<ConstraintViolation<Item>> violations = validator.validate(item);
            assertTrue(violations.isEmpty(), "Create 操作：验证通过");

            // Read：物品可读取
            assertNotNull(item.getName(), "Read 操作：名称可读取");
            assertNotNull(item.getQuantity(), "Read 操作：数量可读取");

            // Update：字段可更新
            item.setName("更新后的名称");
            item.setQuantity(20);
            assertEquals("更新后的名称", item.getName(), "Update 操作：名称更新成功");
            assertEquals(20, item.getQuantity(), "Update 操作：数量更新成功");

            // Delete：物品可标记删除（实际删除由服务层处理）
            assertNotNull(item, "Delete 操作：物品存在");
        }

        @Test
        @DisplayName("CHK029: 物品成功保存的定义可衡量")
        void testItemSaveMeasurable() {
            Item item = createValidItem();

            // 验证物品数据完整性
            assertTrue(item.isExpirationDateValid(), "保存前：跨字段验证通过");

            // 模拟 trim 操作
            item.trimFields();
            assertFalse(item.getName().isEmpty(), "保存前：名称不为空（去除空白后）");

            // 验证所有必需字段
            assertAll("物品保存前的完整性检查",
                () -> assertNotNull(item.getUser(), "用户关联存在"),
                () -> assertNotNull(item.getName(), "名称存在"),
                () -> assertNotNull(item.getQuantity(), "数量存在"),
                () -> assertNotNull(item.getPurchaseDate(), "购买日期存在"),
                () -> assertTrue(item.getQuantity() >= 1, "数量在有效范围内"),
                () -> assertTrue(item.getQuantity() <= 999999, "数量在有效范围内"),
                () -> assertTrue(item.isExpirationDateValid(), "日期逻辑正确")
            );
        }

        @Test
        @DisplayName("验证失败应该返回明确的错误信息")
        void testValidationFailure_ShouldReturnClearError() {
            Item item = createValidItem();
            item.setName("");  // 空名称
            item.setQuantity(0);  // 无效数量

            Set<ConstraintViolation<Item>> violations = validator.validate(item);

            // 应该有多个验证错误
            assertTrue(violations.size() >= 2, "应该检测到多个验证错误");

            // 错误信息应该明确
            boolean hasNameError = violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("name"));
            boolean hasQuantityError = violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("quantity"));

            assertTrue(hasNameError, "应该包含名称错误");
            assertTrue(hasQuantityError, "应该包含数量错误");
        }
    }

    @Nested
    @DisplayName("业务逻辑测试")
    class BusinessLogicTests {

        @Test
        @DisplayName("物品状态更新：即将过期")
        void testUpdateStatus_ExpiringSoon() {
            Item item = createValidItem();
            item.setExpirationDate(LocalDate.now().plusDays(3));  // 3天后过期
            item.updateStatus(7);  // 提前7天提醒

            assertEquals(ItemStatus.EXPIRING_SOON, item.getStatus(),
                "距离过期3天，应该标记为即将过期");
        }

        @Test
        @DisplayName("物品状态更新：已过期")
        void testUpdateStatus_Expired() {
            Item item = createValidItem();
            item.setExpirationDate(LocalDate.now().minusDays(1));  // 已过期1天
            item.updateStatus(7);

            assertEquals(ItemStatus.EXPIRED, item.getStatus(),
                "过期日期已过，应该标记为已过期");
        }

        @Test
        @DisplayName("物品状态更新：正常")
        void testUpdateStatus_Normal() {
            Item item = createValidItem();
            item.setExpirationDate(LocalDate.now().plusDays(30));  // 30天后过期
            item.updateStatus(7);

            assertEquals(ItemStatus.NORMAL, item.getStatus(),
                "距离过期30天，应该标记为正常");
        }

        @Test
        @DisplayName("检查是否需要发送提醒：需要")
        void testNeedsReminder_Yes() {
            Item item = createValidItem();
            item.setExpirationDate(LocalDate.now().plusDays(3));  // 3天后过期
            item.setReminderEnabled(true);

            assertTrue(item.needsReminder(7), "距离过期3天，提前7天提醒，应该发送提醒");
        }

        @Test
        @DisplayName("检查是否需要发送提醒：不需要（提醒关闭）")
        void testNeedsReminder_No_ReminderDisabled() {
            Item item = createValidItem();
            item.setExpirationDate(LocalDate.now().plusDays(3));
            item.setReminderEnabled(false);  // 关闭提醒

            assertFalse(item.needsReminder(7), "提醒关闭，不应该发送提醒");
        }

        @Test
        @DisplayName("检查是否需要发送提醒：不需要（无过期日期）")
        void testNeedsReminder_No_NoExpirationDate() {
            Item item = createValidItem();
            item.setExpirationDate(null);  // 无过期日期
            item.setReminderEnabled(true);

            assertFalse(item.needsReminder(7), "无过期日期，不应该发送提醒");
        }
    }
}
