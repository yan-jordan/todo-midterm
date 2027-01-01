package todo.cli;

import todo.model.*;
import todo.service.*;
import java.util.*;

public final class Cli {
    private final AccountService account;
    private final BoardService boards;
    private final TaskService tasks;
    private final Scanner in = new Scanner(System.in);

    public Cli(AccountService account, BoardService boards, TaskService tasks) {
        this.account = account;
        this.boards = boards;
        this.tasks = tasks;
    }

    private String read(String prompt) {
        System.out.print(prompt + " > ");
        return in.nextLine();
    }

    private String password() {
        if (System.console() == null) return read("رمز");
        char[] input = System.console().readPassword("رمز > ");
        if (input == null) throw new NoSuchElementException();
        try { return new String(input); }
        finally { Arrays.fill(input, (char) 0); }
    }

    private int id(String kind) {
        return Integer.parseInt(read("شناسه " + kind).strip());
    }

    private void show(Task t) {
        System.out.printf("#%d | %s | %s | %s | %s%n", t.id(), t.title(), t.priority().label,
                t.due() == null ? "بدون مهلت" : t.due(), t.done() ? "انجام‌شده" : "انجام‌نشده");
    }

    private void execute(String cmd) {
        if (!Set.of("1","2","0").contains(cmd)) account.owner();
        switch (cmd) {
            case "1" -> account.register(read("نام کاربری"), password());
            case "2" -> account.login(read("نام کاربری"), password());
            case "3" -> account.logout();
            case "4" -> System.out.println("شناسه فهرست " + boards.create(read("نام فهرست")).id());
            case "5" -> {
                var lists = boards.lists();
                if (lists.isEmpty()) System.out.println("فهرستی ندارید");
                lists.forEach((b, n) -> System.out.printf("#%d | %s | باقی‌مانده %d%n", b.id(), b.name(), n));
                return;
            }
            case "6" -> boards.drop(id("فهرست"));
            case "7", "9" -> {
                boolean adding = cmd.equals("7");
                int key = id(adding ? "فهرست" : "کار");
                if (adding) boards.board(key);
                else show(tasks.editable(key));
                String title = read("عنوان");
                String level = read("اولویت کم، متوسط یا زیاد").strip();
                String due = read("مهلت YYYY-MM-DD یا - برای حذف مهلت").strip();
                if (adding) show(tasks.add(key, title, level, due));
                else tasks.edit(key, title, level, due);
            }
            case "8" -> {
                var rows = tasks.items(id("فهرست"));
                if (rows.isEmpty()) System.out.println("فهرست خالی است");
                rows.forEach(this::show);
                return;
            }
            case "10" -> {
                int key = id("کار");
                show(tasks.task(key));
                boolean done = switch (read("۱ انجام‌شده / ۰ انجام‌نشده").strip()) {
                    case "1","۱" -> true;
                    case "0","۰" -> false;
                    default -> throw new IllegalArgumentException("وضعیت نامعتبر است");
                };
                tasks.status(key, done);
            }
            case "11" -> {
                int key = id("کار");
                show(tasks.task(key));
                String answer = read("حذف شود؟ بله/y").strip();
                boolean yes = answer.equals("بله") || answer.equalsIgnoreCase("y");
                tasks.delete(key, yes);
                if (!yes) { System.out.println("حذف لغو شد"); return; }
            }
            case "12" -> {
                var late = tasks.overdue();
                if (late.isEmpty()) System.out.println("کار عقب‌افتاده ندارید");
                late.forEach(i -> { System.out.print(i.boardName() + " | "); show(i.task()); });
                return;
            }
            default -> throw new IllegalArgumentException("گزینه نامعتبر است");
        }
        System.out.println("انجام شد");
    }

    public void run() {
        System.out.println("مدیریت کارهای روزانه | داده‌ها فقط تا پایان اجرا باقی می‌مانند");
        while (true) {
            System.out.println("""
                    1 ثبت‌نام   2 ورود   3 خروج از حساب   0 پایان
                    4 ساخت فهرست   5 فهرست‌ها   6 حذف فهرست
                    7 افزودن کار   8 نمایش   9 ویرایش   10 وضعیت   11 حذف   12 عقب‌افتاده‌ها""");
            try {
                String cmd = read("انتخاب").strip();
                if (cmd.equals("0") || cmd.equals("۰")) return;
                execute(Integer.toString(Integer.parseInt(cmd)));
            } catch (todo.port.StorageException e) {
                System.out.println("خطای دسترسی به داده‌ها");
            } catch (NumberFormatException e) {
                System.out.println("عدد معتبر وارد کنید");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            } catch (NoSuchElementException eof) {
                return;
            }
        }
    }
}
