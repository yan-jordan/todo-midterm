import todo.model.*;
import todo.service.*;
import todo.memory.*;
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
        var store = new MemoryTasks();
        var account = new AccountService(new MemoryUsers());
        var boards = new BoardService(account, new MemoryBoards(), store);
        var tasks = new TaskService(account, boards, store, clock);
        String pw = "abcd1234", today = "2028-02-28", next = "2028-02-29";
        rejects(() -> account.register(" ", pw), "الزامی");
        rejects(() -> account.register("A", "1234567"), "رمز");
        rejects(() -> account.register("A", "        "), "رمز");
        account.register(" A ", pw);
        rejects(() -> account.register("A", pw), "تکراری");
        account.register("B", pw);
        pass(1);
        rejects(() -> account.login("A", "wrong"), "نادرست");
        rejects(boards::lists, "وارد");
        account.login("A", pw);
        check(boards.lists().isEmpty());
        pass(2);
        account.logout();
        List<Runnable> ops = List.of(() -> boards.create("X"), boards::lists, () -> boards.drop(1),
                () -> tasks.add(1,"x","low",""), () -> tasks.items(1), () -> tasks.edit(1,"x","low",""),
                () -> tasks.status(1,true), () -> tasks.delete(1,true), tasks::overdue);
        ops.forEach(op -> rejects(op, "وارد"));
        account.login("A", pw);
        pass(3);
        rejects(() -> boards.create(" "), "طول");
        rejects(() -> boards.create("x".repeat(41)), "طول");
        Board b = boards.create(" X "), c = boards.create("y".repeat(40));
        check(b.name().equals("X") && b.id() == 1);
        rejects(() -> boards.create("X"), "تکراری");
        pass(4);
        check(boards.lists().equals(Map.of(b,0L,c,0L)));
        pass(5);
        boards.drop(boards.create("temp").id());
        rejects(() -> tasks.items(3), "مورد یافت نشد");
        check(boards.lists().size() == 2);
        rejects(() -> tasks.add(1," ","low",""), "طول");
        rejects(() -> tasks.add(1,"x".repeat(81),"low",""), "طول");
        rejects(() -> tasks.add(1,"x","urgent",""), "اولویت");
        for (String d : List.of("2028-02-27","2028-02-30","2028-2-29","abc"))
            rejects(() -> tasks.add(1,"x","low",d), "مهلت");
        Task first = tasks.add(1," x ","زیاد",next);
        check(first.id() == 1 && first.title().equals("x") && !first.done());
        Task second = tasks.add(2,"x","medium",today);
        Task third = tasks.add(1,"x","low",today);
        Task other = tasks.add(2,"z".repeat(80),"low","-");
        check(other.due() == null && second.id() != third.id());
        pass(7);
        check(tasks.items(1).equals(List.of(first,third)));
        check(tasks.items(2).equals(List.of(second,other)));
        pass(8);
        rejects(() -> tasks.edit(1,"new","LOW","bad"), "مهلت");
        rejects(() -> tasks.edit(1,"new","bad",""), "اولویت");
        rejects(() -> tasks.edit(1," ","low",""), "طول");
        check(tasks.task(1).equals(first));
        tasks.edit(1,"new","کم","-");
        check(tasks.task(1).due() == null && tasks.task(1).priority() == Priority.LOW);
        tasks.edit(1,"x","زیاد",next);
        tasks.status(1,true);
        rejects(() -> tasks.edit(1,"new","low",""), "ویرایش");
        pass(9);
        rejects(() -> tasks.status(1,true), "تکراری");
        check(boards.lists().get(b) == 1);
        tasks.status(1,false);
        check(boards.lists().get(b) == 2);
        rejects(() -> tasks.status(1,false), "تکراری");
        pass(10);
        tasks.delete(1,false);
        check(tasks.task(1).equals(first));
        Board temp = boards.create("temp");
        int id = tasks.add(temp.id(),"test","low",today).id();
        tasks.status(id,true);
        rejects(() -> boards.drop(temp.id()), "خالی نیست");
        check(boards.lists().get(temp) == 0);
        pass(6);
        account.login("B",pw);
        check(boards.create("X").ownerId() != b.ownerId());
        for (int i = 2; i < 8; i++) rejects(ops.get(i), "مورد یافت نشد");
        rejects(() -> tasks.delete(999,true), "مورد یافت نشد");
        check(tasks.overdue().isEmpty());
        account.login("A",pw);
        check(tasks.task(1).equals(first) && boards.lists().get(b) == 2);
        check(tasks.overdue().isEmpty());
        clock.day = LocalDate.parse(next);
        check(tasks.overdue().equals(List.of(new Item(c.name(),second), new Item("X",third))));
        clock.day = clock.day.plusDays(1);
        check(tasks.overdue().stream().map(i -> i.task().id()).toList().equals(List.of(2,3,1)));
        account.login("B",pw);
        check(tasks.overdue().isEmpty());
        account.login("A",pw);
        pass(12);
        tasks.delete(id,true);
        boards.drop(temp.id());
        tasks.delete(1,true);
        check(tasks.items(1).equals(List.of(third)));
        pass(11);
        System.out.println(checks + " checks passed");
    }
}
