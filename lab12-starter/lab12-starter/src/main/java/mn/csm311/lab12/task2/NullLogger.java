package mn.csm311.lab12.task2;

/**
 * ДААЛГАВАР 2b: Null Object Pattern.
 */
public class NullLogger implements Logger {

    // TODO 2.2: Logger интерфэйсийн аргуудыг хэрэгжүүл.
    
    @Override
    public void log(String message) {
        // ЮУ Ч хийхгүй (console-д юу ч хэвлэхгүй).
        // Лог бичих шаардлагагүй үед энэ методыг дуудахад алдаа гарахгүй.
    }

    @Override
    public int logCount() {
        // Юу ч лог хийгээгүй учраас үргэлж 0 буцаана.
        return 0;
    }
}