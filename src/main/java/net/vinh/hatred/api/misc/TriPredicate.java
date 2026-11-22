package net.vinh.hatred.api.misc;

import java.util.Objects;

/**
 * Represents a tri-predicate (boolean-valued tri-function) of three arguments.
 *
 * <p>This is a functional interface
 * whose functional method is {@link #test(Object, Object, Object)}.
 *
 * @param <T> the type of the first input
 * @param <U> the type of the second input
 * @param <P> the type of the third input
 *
 * @since Amphorean Hatred 2.0.1
 */
@FunctionalInterface
public interface TriPredicate<T, U, P> {
    /**
     * Evaluates this tri-predicate on the given arguments.
     *
     * @param t the first input argument
     * @param u the second input argument
     * @param p the third input argument
     * @return {@code true} if the input argument matches the tri-predicate,
     * otherwise {@code false}
     */
    boolean test(T t, U u, P p);

    /**
     * Returns a composed tri-predicate that represents a short-circuiting logical
     * AND of this tri-predicate and another.  When evaluating the composed
     * tri-predicate, if this tri-predicate is {@code false}, then the {@code other}
     * tri-predicate is not evaluated.
     *
     * <p>Any exceptions thrown during evaluation of either tri-predicate are relayed
     * to the caller; if evaluation of this tri-predicate throws an exception, the
     * {@code other} tri-predicate will not be evaluated.
     *
     * @param other a tri-predicate that will be logically-ANDed with this
     *              tri-predicate
     * @return a composed tri-predicate that represents the short-circuiting logical
     * AND of this tri-predicate and the {@code other} tri-predicate
     * @throws NullPointerException if other is null
     */
    default TriPredicate<T, U, P> and(TriPredicate<? super T, ? super U, ? super P> other) {
        Objects.requireNonNull(other);
        return (t, u, p) -> test(t, u, p) && other.test(t, u, p);
    }

    /**
     * Returns a tri-predicate that represents the logical negation of this
     * predicate.
     *
     * @return a tri-predicate that represents the logical negation of this
     * predicate
     */
    default TriPredicate<T, U, P> negate() {
        return (t, u, p) -> !test(t, u, p);
    }

    /**
     * Returns a composed tri-predicate that represents a short-circuiting logical
     * OR of this tri-predicate and another.  When evaluating the composed
     * tri-predicate, if this tri-predicate is {@code true}, then the {@code other}
     * tri-predicate is not evaluated.
     *
     * <p>Any exceptions thrown during evaluation of either tri-predicate are relayed
     * to the caller; if evaluation of this tri-predicate throws an exception, the
     * {@code other} tri-predicate will not be evaluated.
     *
     * @param other a tri-predicate that will be logically-ORed with this
     *              tri-predicate
     * @return a composed tri-predicate that represents the short-circuiting logical
     * OR of this tri-predicate and the {@code other} tri-predicate
     * @throws NullPointerException if other is null
     */
    default TriPredicate<T, U, P> or(TriPredicate<? super T, ? super U, ? super P> other) {
        Objects.requireNonNull(other);
        return (t, u, p) -> test(t, u, p) || other.test(t, u, p);
    }

    /**
     * Returns a tri-predicate that is the negation of the supplied tri-predicate.
     * This is accomplished by returning result of the calling
     * {@code target.negate()}.
     *
     * @param <T> the type of the first input
     * @param <U> the type of the second input
     * @param <P> the type of the third input
     *
     * @param target  tri-predicate to negate
     *
     * @return a tri-predicate that negates the results of the supplied tri-predicate
     *
     * @throws NullPointerException if target is null
     */
    static <T, U, P> TriPredicate<T, U, P> not(TriPredicate<? super T, ? super U, ? super P> target) {
        Objects.requireNonNull(target);
        return (t, u, p) -> !target.test(t, u, p);
    }
}
