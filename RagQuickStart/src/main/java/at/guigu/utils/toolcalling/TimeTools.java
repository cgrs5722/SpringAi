package at.guigu.utils.toolcalling;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class TimeTools {


    /**
     * @Tool：标记指定工具方法为一个可供大语言模型（LLM）调用的工具函数
     * *description：告知LLM该工具方法的作用
     * @ToolParam：标记工具方法的参数为工具调用的参数，提供参数的描述信息，帮助 LLM 正确构造参数值
     * *description：描述工具方法参数的用途和格式，帮助 LLM 正确构造参数值
     * @param zoneId
     * @return
     */
    @Tool(description = "通过时区id实时获取当前时间")
    public String getTimeByZoneId(@ToolParam(description = "时区id, 比如 Asia/Shanghai")
                                  String zoneId) {
        ZoneId zid = ZoneId.of(zoneId);
        ZonedDateTime zonedDateTime = ZonedDateTime.now(zid);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");
        return zonedDateTime.format(formatter);
    }
}
