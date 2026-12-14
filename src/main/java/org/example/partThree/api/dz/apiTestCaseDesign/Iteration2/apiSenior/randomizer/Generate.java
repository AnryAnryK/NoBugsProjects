package org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.randomizer;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import java.util.function.BiConsumer;

public final class Generate {

	private static final EasyRandom EASY_RANDOM = new EasyRandom(
			new EasyRandomParameters()
					.stringLengthRange(5, 15)
					.collectionSizeRange(1, 3)
	);

	private Generate() {}

	public static <T> T generate(Class<T> clazz) {
		return EASY_RANDOM.nextObject(clazz);
	}

	public static <T> T generate(Class<T> clazz, BiConsumer<T, Long> setter, Long value) {
		T obj = generate(clazz);
		setter.accept(obj, value);
		return obj;
	}

	public static <T> T generate(Class<T> clazz, BiConsumer<T, Double> setter, Double value) {
		T obj = generate(clazz);
		setter.accept(obj, value);
		return obj;
	}

	public static <T> T generate(Class<T> clazz, BiConsumer<T, String> setter, String value) {
		T obj = generate(clazz);
		setter.accept(obj, value);
		return obj;
	}

	public static <T> T generate(Class<T> clazz,
	                             BiConsumer<T, Long> setter1, Long value1,
	                             BiConsumer<T, Double> setter2, Double value2) {
		T obj = generate(clazz);
		setter1.accept(obj, value1);
		setter2.accept(obj, value2);
		return obj;
	}
	public static <T> T generate(Class<T> clazz,
	                             BiConsumer<T, Long> setter1, Long value1,
	                             BiConsumer<T, Long> setter2, Long value2,
	                             BiConsumer<T, Double> setter3, Double value3) {
		T obj = generate(clazz);
		setter1.accept(obj, value1);
		setter2.accept(obj, value2);
		setter3.accept(obj, value3);
		return obj;
	}

	public static <T> T generate(Class<T> clazz,
	                             BiConsumer<T, String> setter1, String value1,
	                             BiConsumer<T, String> setter2, String value2) {
		T obj = generate(clazz);
		setter1.accept(obj, value1);
		setter2.accept(obj, value2);
		return obj;
	}
}
