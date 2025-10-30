package org.paddleproject.paddle.utils;

import org.paddleproject.paddle.entity.Charts;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class ChartsUtil {
    public static final List<String> experiences =Arrays.asList(
            "无经验","经验不限","1年以下","1-3年","3-5年","5-10年","10年以上"
    );

    public static final List<String> qualification = Arrays.asList(
            "学历不限", "初中及以下", "中专/中技", "高中", "大专", "本科", "硕士", "博士"
    );

    public static List<Charts> sortClassification(Charts[] data,List<String> aim){
        Arrays.sort(data,new Comparator<Charts>(){
            @Override
            public int compare(Charts chart1, Charts chart2) {
                Integer index1 = aim.indexOf(chart1.getClassification());
                Integer index2 = aim.indexOf(chart2.getClassification());
                // 如果未找到分类，返回较大的索引值（即认为在最后）
                if (index1 < 0) index1 = aim.size();
                if (index2 < 0) index2 = aim.size();
                return index1.compareTo(index2);
            }
        });
        return List.of(data);
    }
}
