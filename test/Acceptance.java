import todo.model.*;
import todo.service.Todo;
import java.time.*;
import java.util.*;

public class Acceptance {
    static final class CalendarClock extends Clock {
        LocalDate day = LocalDate.of(2028, 2, 28);
        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId zone) { return Clock.fixed(instant(), zone); }
        public Instant instant() { return day.atStartOfDay(getZone()).toInstant(); }
    }

    static int checks;
    static void check(boolean ok) {
        if (!ok) throw new AssertionError("Check " + (checks + 1));
        checks++;
    }

    static void rejects(Runnable action, String expected) {
        try { action.run(); }
        catch (IllegalArgumentException e) { check(e.getMessage().contains(expected)); return; }
        throw new AssertionError("Expected rejection " + expected);
    }

    static void pass(int story) { System.out.println("US" + story + " PASS"); }

    public static void main(String[] args) {
        var clock = new CalendarClock();
        var a = new Todo(clock);
        String pw = "abcd1234", today = "2028-02-28", next = "2028-02-29";
        rejects(() -> a.register(" ", pw), "الزامی");
        rejects(() -> a.register("A", "1234567"), "رمز");
        rejects(() -> a.register("A", "        "), "رمز");
        a.register(" A ", pw);
        rejects(() -> a.register("A", pw), "تکراری");
        a.register("B", pw);
        pass(1);
        rejects(() -> a.login("A", "wrong"), "نادرست");
        rejects(a::lists, "وارد");
        a.login("A", pw);
        check(a.lists().isEmpty());
        pass(2);
        a.logout();
        List<Runnable> ops = List.of(() -> a.create("X"), a::lists, () -> a.drop(1),
                () -> a.add(1,"x","low",""), () -> a.items(1), () -> a.edit(1,"x","low",""),
                () -> a.status(1,true), () -> a.delete(1,true), a::overdue);
        ops.forEach(op -> rejects(op, "وارد"));
        a.login("A", pw);
        pass(3);
        rejects(() -> a.create(" "), "طول");
        rejects(() -> a.create("x".repeat(41)), "طول");
        Board b = a.create(" X "), c = a.create("y".repeat(40));
        check(b.name().equals("X") && b.id() == 1);
        rejects(() -> a.create("X"), "تکراری");
        pass(4);
        check(a.lists().equals(Map.of(b,0L,c,0L)));
        pass(5);
        a.drop(a.create("temp").id());
        rejects(() -> a.items(3), "مورد یافت نشد");
        check(a.lists().size() == 2);
        rejects(() -> a.add(1," ","low",""), "طول");
        rejects(() -> a.add(1,"x".repeat(81),"low",""), "طول");
        rejects(() -> a.add(1,"x","urgent",""), "اولویت");
        for (String d : List.of("2028-02-27","2028-02-30","2028-2-29","abc"))
            rejects(() -> a.add(1,"x","low",d), "مهلت");
        Task first = a.add(1," x ","زیاد",next);
        check(first.id() == 1 && first.title().equals("x") && !first.done());
        Task second = a.add(2,"x","medium",today);
        Task third = a.add(1,"x","low",today);
        Task other = a.add(2,"z".repeat(80),"low","-");
        check(other.due() == null && second.id() != third.id());
        pass(7);
        check(a.items(1).equals(List.of(first,third)));
        check(a.items(2).equals(List.of(second,other)));
        pass(8);
        rejects(() -> a.edit(1,"new","LOW","bad"), "مهلت");
        rejects(() -> a.edit(1,"new","bad",""), "اولویت");
        rejects(() -> a.edit(1," ","low",""), "طول");
        check(a.task(1).equals(first));
        a.edit(1,"new","کم","-");
        check(a.task(1).due() == null && a.task(1).priority() == Priority.LOW);
        a.edit(1,"x","زیاد",next);
        a.status(1,true);
        rejects(() -> a.edit(1,"new","low",""), "ویرایش");
        pass(9);
        rejects(() -> a.status(1,true), "تکراری");
        check(a.lists().get(b) == 1);
        a.status(1,false);
        check(a.lists().get(b) == 2);
        rejects(() -> a.status(1,false), "تکراری");
        pass(10);
        a.delete(1,false);
        check(a.task(1).equals(first));
        Board temp = a.create("temp");
        int id = a.add(temp.id(),"test","low",today).id();
        a.status(id,true);
        rejects(() -> a.drop(temp.id()), "خالی نیست");
        check(a.lists().get(temp) == 0);
        pass(6);
        a.login("B",pw);
        check(a.create("X").ownerId() != b.ownerId());
        for (int i = 2; i < 8; i++) rejects(ops.get(i), "مورد یافت نشد");
        rejects(() -> a.delete(999,true), "مورد یافت نشد");
        check(a.overdue().isEmpty());
        a.login("A",pw);
        check(a.task(1).equals(first) && a.lists().get(b) == 2);
        check(a.overdue().isEmpty());
        clock.day = LocalDate.parse(next);
        check(a.overdue().equals(List.of(new Item(c.name(),second), new Item("X",third))));
        clock.day = clock.day.plusDays(1);
        check(a.overdue().stream().map(i -> i.task().id()).toList().equals(List.of(2,3,1)));
        a.login("B",pw);
        check(a.overdue().isEmpty());
        a.login("A",pw);
        pass(12);
        a.delete(id,true);
        a.drop(temp.id());
        a.delete(1,true);
        check(a.items(1).equals(List.of(third)));
        pass(11);
        System.out.println(checks + " checks passed");
    }
}
