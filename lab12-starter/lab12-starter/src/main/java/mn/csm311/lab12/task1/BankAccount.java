package mn.csm311.lab12.task1;
 
/**
 * Энгийн банкны дансны анги.
 *
 * Design by Contract:
 *   Invariant     : balance >= 0  (бүх аргын дараа биелнэ)
 *   Precondition  : арга бүрийн эхэнд параметр шалгана
 *   Postcondition : withdraw-ын дараа assert-ээр баталгаажна
 */
public class BankAccount {
 
    private final String owner;
    private long balance; // MNT төгрөг
 
    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------
 
    /**
     * @param owner          дансны эзний нэр (null/blank байж болохгүй)
     * @param initialBalance эхний үлдэгдэл (0 ба түүнээс их байна)
     * @throws IllegalArgumentException precondition зөрчигдвөл
     */
    public BankAccount(String owner, long initialBalance) {
 
        // TODO 1.1 — owner null эсвэл хоосон бол fail-fast
        if (owner == null || owner.isBlank()) {
            throw new IllegalArgumentException(
                    "owner must not be null or blank");
        }
 
        // TODO 1.2 — сөрөг эхний үлдэгдэл зөвшөөрөхгүй
        if (initialBalance < 0) {
            throw new IllegalArgumentException(
                    "initialBalance must be >= 0, got: " + initialBalance);
        }
 
        this.owner   = owner;
        this.balance = initialBalance;
    }
 
    // -----------------------------------------------------------------------
    // Accessors
    // -----------------------------------------------------------------------
 
    public String owner()   { return owner; }
    public long   balance() { return balance; }
 
    // -----------------------------------------------------------------------
    // Operations
    // -----------------------------------------------------------------------
 
    /**
     * Дансны үлдэгдлээс мөнгө гаргах.
     *
     * @param amount гаргах дүн (эерэг байх ёстой)
     * @throws IllegalArgumentException   amount <= 0 үед
     * @throws InsufficientFundsException үлдэгдэл хүрэлцэхгүй үед
     */
    public void withdraw(long amount) {
 
        // TODO 1.3 — сөрөг буюу тэг дүн зөвшөөрөхгүй
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "amount must be > 0, got: " + amount);
        }
 
        // TODO 1.4 — үлдэгдэл хүрэлцэхгүй → тусгай exception
        if (balance < amount) {
            throw new InsufficientFundsException(
                    String.format("insufficient funds: balance=%d, requested=%d",
                                  balance, amount));
        }
 
        balance -= amount;
 
        // TODO 1.5 — Postcondition / Invariant баталгаажуулалт
        // Ажиллуулахын тулд: mvn test -ea  (assert enabled)
        assert balance >= 0 : "invariant violated: balance=" + balance;
    }
 
    /**
     * Дансанд мөнгө нэмэх.
     *
     * @param amount нэмэх дүн (эерэг байх ёстой)
     * @throws IllegalArgumentException amount <= 0 үед
     */
    public void deposit(long amount) {
 
        // TODO 1.9 — сөрөг буюу тэг дүн зөвшөөрөхгүй
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "amount must be > 0, got: " + amount);
        }
 
        balance += amount;
    }
 
    /**
     * Нэг данснаас өөр данс руу мөнгө шилжүүлэх.
     *
     * Атомик байдал: withdraw амжилтгүй болбол deposit ХЭЗЭЭ Ч дуудагдахгүй.
     * Ингэснээр хагас-шилжилт (partial transfer) гарахгүй.
     *
     * @param from   эх данс
     * @param to     очих данс
     * @param amount шилжүүлэх дүн
     * @throws IllegalArgumentException   null эсвэл ижил данс дамжуулбал
     * @throws InsufficientFundsException from дансны үлдэгдэл хүрэлцэхгүй үед
     */
    public static void transfer(BankAccount from, BankAccount to, long amount) {
 
        // TODO 1.6 — null шалгалт (fail-fast)
        if (from == null || to == null) {
            throw new IllegalArgumentException(
                    "from and to accounts must not be null");
        }
 
        // TODO 1.7 — нэг данс руу шилжүүлэхийг хориглох
        //            == нь reference харьцуулалт — equals() биш
        if (from == to) {
            throw new IllegalArgumentException(
                    "cannot transfer to the same account");
        }
 
        // TODO 1.8 — эхлээд withdraw; алдаа гарвал deposit дуудагдахгүй
        from.withdraw(amount); // InsufficientFundsException гарвал зогсоно
        to.deposit(amount);    // withdraw амжилттай болсны дараа л гүйцэтгэнэ
    }
}