package garden.ephemeral.hex.testing.annotation

import kotlin.reflect.KClass

/**
 * Annotation marking the subject of the test. Primarily to ease navigation to the class
 * being tested.
 *
 * If you want to specify multiple subjects, you can add multiple of this annotation.
 *
 * If you're not testing a class, but rather a file, you can use
 * [@Subject.File][Subject.File] instead.
 *
 * @property klass the class being tested.
 */
@Retention(AnnotationRetention.SOURCE)
@MustBeDocumented
@Repeatable
@Testable
annotation class Subject(val klass: KClass<out Any>) {

    /**
     * Alternative annotation to [@Subject][Subject] where you can name a source file you're testing,
     * for those cases where you're not testing a class or object.
     *
     * @property filename the name of the file being tested.
     */
    @Retention(AnnotationRetention.SOURCE)
    @MustBeDocumented
    @Repeatable
    @Testable
    annotation class File(val filename: String)
}
