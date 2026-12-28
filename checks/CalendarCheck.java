package in.satwik.rama;
import java.time.*;
class CalendarCheck {
    public static void main(String[] args) {
        String[] dates=Festival.DEFAULTS;
        assert Festival.parse(dates[0]).size()==25;
        assert Festival.find(dates,LocalDate.of(2027,1,19))==1;
        assert Festival.find(dates,LocalDate.of(2027,4,15))==2;
        assert Festival.find(dates,LocalDate.of(2027,4,20))==3;
        assert Festival.find(dates,LocalDate.of(2028,4,20))==0;
        assert Festival.parse("2028-02-29, 2028-03-06").size()==2;
        try {Festival.parse("2027-02-29");throw new AssertionError();}catch(DateTimeException ok){}
        assert Festival.beads(0)==0 && Festival.beads(50)==54 && Festival.beads(100)==108;
        for(int i=1;i<=100;i++) assert Festival.beads(i)>Festival.beads(i-1);
        System.out.println("Calendar and battery checks passed");
    }
}
