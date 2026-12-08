package com.sw.blog;

import com.sw.blog.util.MentionUtil;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** v3.7.0 P1：@提及解析测试。 */
class MentionUtilTest {

    @Test
    void parsesMentionsWithDedup() {
        List<String> names = MentionUtil.parse("你好 @张三 和 @李四，还有 @张三");
        assertEquals(2, names.size());
        assertEquals("张三", names.get(0));
        assertEquals("李四", names.get(1));
    }

    @Test
    void ignoresShortAndInvalidMentions() {
        assertTrue(MentionUtil.parse("(@A) 和 @!@#").isEmpty());
    }

    @Test
    void joinsAndParsesUserIds() {
        String raw = MentionUtil.joinUserIds(Arrays.asList(1L, 2L, 34L));
        assertEquals("1,2,34", raw);
        List<Long> ids = MentionUtil.parseUserIds(raw);
        assertEquals(Arrays.asList(1L, 2L, 34L), ids);
    }
}
