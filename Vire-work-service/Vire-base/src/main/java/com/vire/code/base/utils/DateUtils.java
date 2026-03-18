package com.vire.code.base.utils;

import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;

/**
 * 时间处理工具
 *
 * @author vire
 * @date 2021/3/25 0025 16:05
 */
public class DateUtils {

    /**
     * 将date 类型转化为XMLGregorianCalendar
     *
     * @param date 时间
     * @return javax.xml.datatype.XMLGregorianCalendar
     * @author vire
     * @date 2021/3/25 0025 16:15
     */
    public static XMLGregorianCalendar dateToXMLDate(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);

        DatatypeFactory datatypeFactory = null;
        try {
            datatypeFactory = DatatypeFactory.newInstance();
        } catch (DatatypeConfigurationException e) {
            e.printStackTrace();
        }
        XMLGregorianCalendar dataType = datatypeFactory.newXMLGregorianCalendar();
        dataType.setYear(calendar.get(Calendar.YEAR));
        // 由于 Calendar.MONTH 取值范围为0-11，需要加一
        dataType.setMonth(calendar.get(Calendar.MONTH) + 1);
        dataType.setDay(calendar.get(Calendar.DAY_OF_MONTH));
        dataType.setHour(calendar.get(Calendar.HOUR_OF_DAY));
        dataType.setMinute(calendar.get(Calendar.MINUTE));
        dataType.setSecond(calendar.get(Calendar.SECOND));
        return dataType;
    }

    /**
     * 将XMLGregorianCalendar 转换为Date
     *
     * @param xmlGregorianCalendar
     * @return java.util.Date
     * @author vire
     * @date 2021/3/25 0025 16:16
     */
    public static Date xmlToDate(XMLGregorianCalendar xmlGregorianCalendar) {
        return xmlGregorianCalendar.toGregorianCalendar().getTime();
    }

    public static int getCurrentYear() {
        LocalDate now = LocalDate.now();
        return now.getYear();
    }

    public static int getCurrentMonth() {
        LocalDate now = LocalDate.now();
        return now.getMonthValue();
    }

}
