package in.satwik.rama;

import java.time.*;
import java.util.*;

final class Festival {
    static final String[] LABELS={"","एकादशी","राम नवमी","हनुमान जयंती"};
    static final int[] COLORS={0,0xff84e4b3,0xffffd169,0xffff9260};
    static final String[] DEFAULTS={
        "2027-01-03 2027-01-19 2027-02-02 2027-02-17 2027-03-04 2027-03-18 2027-04-02 2027-04-17 2027-05-02 2027-05-16 2027-06-01 2027-06-14 2027-06-30 2027-07-14 2027-07-30 2027-08-12 2027-08-28 2027-09-11 2027-09-26 2027-10-11 2027-10-26 2027-11-10 2027-11-24 2027-12-09 2027-12-23",
        "2027-04-15","2027-04-20"
    };
    static SortedSet<LocalDate> parse(String text) {
        SortedSet<LocalDate> days=new TreeSet<>();
        for(String token:text.trim().split("[,\\s]+"))
            if(!token.isEmpty()) days.add(LocalDate.parse(token));
        return days;
    }
    static int find(String[] lists,LocalDate day) {
        for(int i=lists.length-1;i>=0;i--) if(parse(lists[i]).contains(day)) return i+1;
        return 0;
    }
    static int beads(int percent) {
        return Math.round(Math.min(100,Math.max(0,percent))*1.08f);
    }
}
