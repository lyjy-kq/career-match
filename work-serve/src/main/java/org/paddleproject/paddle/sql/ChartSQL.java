package org.paddleproject.paddle.sql;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.paddleproject.paddle.entity.Charts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

//待定
public class ChartSQL {
    String url = "jdbc:mysql://120.55.84.14:3306/111";
    @Value("${spring.datasource.username}")
    String user = "111";
    String password = "123456";
    Connection conn;
    BufferedReader reader;
    Statement stmt;
    public static final String[] provinceNames = {
            "上海", "浙江", "北京", "广东", "江苏", "湖北", "安徽", "陕西",
            "福建", "四川", "湖南", "江西", "重庆", "云南", "河南", "山东",
            "天津", "贵州", "辽宁", "河北", "河北省", "西藏", "内蒙古",
            "吉林", "广西", "海南", "新疆", "黑龙江", "宁夏", "青海",
            "甘肃", "山西"
    };
    public static final String[] experiences = {
            "无经验","经验不限","1年以下","1-3年","3-5年","5-10年","10年以上"
    };
    public static final String[] salary = {
            "5000元以下","5000-9999元/月","10000-19999元/月","20000-29999元/月","30000元/月及以上"
    };

    public static final String[] qualification = {
           "学历不限", "初中及以下", "中专/中技","高中","大专","本科","硕士","博士"
    };

    public static final String[] nature = {
            "国企","外企","合资","民营","上市公司","股份制企业","事业单位","其他"
    };

    public static final String[] CNNRe = {
            "工作方法","工作经验","能力","知识","工具","其它"
    };





    public static final String[] chartNames = {
            "学历分布及对应薪资分布","地区分布及对应薪资分布","经验分布及对应薪资分布","企业性质","所属领域"
    };

    public ChartSQL() throws SQLException, FileNotFoundException {
        System.out.println(url+user+password);
       this.conn = DriverManager.getConnection(url, user, password);
       this.reader = new BufferedReader(new FileReader("D:\\IDEA\\IDEA_javaProject\\Paddle\\src\\main\\resources\\SQLscript\\chart.sql"));
       this.stmt = conn.createStatement();
    }
    public void close() throws IOException, SQLException {
        if (reader != null) {
            reader.close();
        }
        if (conn != null) {
            conn.close();
        }
    }


    public Charts twoColumn(String chartName) throws SQLException, IOException {
        String line = this.reader.readLine().trim();
        ResultSet rs = null;
        if (line.startsWith("SELECT")) {
            rs = stmt.executeQuery(line);
        }
        JSONArray jsonArray = new JSONArray();
        while (rs.next()) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("x", rs.getString(1));
            jsonObject.put("y", rs.getInt(2));
            // 将构建好的JSONObject添加到JSONArray中
            jsonArray.add(jsonObject);
        }
        // 将JSONArray转换为JSON字符串
        String jsonString = jsonArray.toJSONString();
        return new Charts(chartName,jsonString);
    }

    public List<Charts> threeColumn(String chartName, String[] classifications) throws IOException, SQLException {
        Map<String, JSONArray> salarySectionMap = new HashMap<>();
        Map<String, Integer> additionIntMap = new HashMap<>();
        List<Charts> re = new ArrayList<>();
        //初始化两个Map
        String[] initMap = java.util.Arrays.stream(classifications)
                .distinct()
                .toArray(String[]::new);
        for (String str : initMap) {
            salarySectionMap.put(str, new JSONArray());
            additionIntMap.put(str,null);
        }
        //执行第一个SELECT
        String line = this.reader.readLine().trim();
        ResultSet rs = null;
        if (line.startsWith("SELECT")) {
            rs = stmt.executeQuery(line);
        }
        while (rs.next()) {
            JSONObject jsonObject = new JSONObject();
            String classification = rs.getString(1);
            jsonObject.put("x", rs.getString(2)); //区间
            jsonObject.put("y", rs.getInt(3)); //数量
            salarySectionMap.get(classification).add(jsonObject);
        }
        //执行第二个SELECT
        line = this.reader.readLine().trim();
        rs = null;
        if (line.startsWith("SELECT")) {
            rs = stmt.executeQuery(line);
        }
        while (rs.next()) {
            JSONObject jsonObject = new JSONObject();
            String location = rs.getString(1);
            int average = rs.getInt(2);   //统计数量
            additionIntMap.put(location,average);
        }
        for (String key : initMap) {
            String jsonString = salarySectionMap.get(key).toJSONString();
            int addition = additionIntMap.get(key);
            re.add(new Charts(chartName,key,jsonString,addition));
        }
        System.out.println(re);
        return re;
    }
}
