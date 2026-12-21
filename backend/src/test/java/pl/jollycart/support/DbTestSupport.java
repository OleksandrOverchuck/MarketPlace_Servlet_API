package pl.jollycart.support;

import java.util.function.Supplier;

import org.mockito.MockedStatic;
import org.mockito.Mockito;

import pl.jollycart.db.Db;

/** Executes application transaction callbacks directly so unit tests need no live database. */
public final class DbTestSupport {
    private DbTestSupport() {}

    public static MockedStatic<Db> mockTransactions() {
        MockedStatic<Db> mocked = Mockito.mockStatic(Db.class);
        mocked.when(() -> Db.inTransaction(org.mockito.ArgumentMatchers.<Supplier<Object>>any()))
                .thenAnswer(invocation -> invocation.<Supplier<Object>>getArgument(0).get());
        mocked.when(() -> Db.inTransaction(Mockito.any(Runnable.class)))
                .thenAnswer(invocation -> {
                    ((Runnable) invocation.getArgument(0)).run();
                    return null;
                });
        mocked.when(() -> Db.afterCommit(Mockito.any(Runnable.class)))
                .thenAnswer(invocation -> {
                    ((Runnable) invocation.getArgument(0)).run();
                    return null;
                });
        return mocked;
    }
}
