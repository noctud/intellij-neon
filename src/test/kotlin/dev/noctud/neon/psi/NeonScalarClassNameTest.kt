package dev.noctud.neon.psi

import com.intellij.psi.util.PsiTreeUtil
import dev.noctud.neon.BasePsiParsingTestCase
import dev.noctud.neon.parser.NeonParserDefinition
import dev.noctud.neon.psi.impl.elements.NeonScalarImpl

class NeonScalarClassNameTest : BasePsiParsingTestCase(NeonParserDefinition()) {
    override fun getTestDataPath(): String = "src/test/data/psi"

    fun testClassName() {
        for ((value, fqn) in listOf(
            "App\\Model\\Foo" to "App\\Model\\Foo",
            "\\App\\Model\\Foo" to "\\App\\Model\\Foo",
            "@App\\Model\\Foo" to "App\\Model\\Foo",
            "App\\Model\\Foo::create" to "App\\Model\\Foo",
            "App\\Model\\Foo-bar" to "App\\Model\\Foo",
            "App\\Model\\Foo.bar" to "App\\Model\\Foo",
            "App\\Model\\*Repository" to "App\\Model",
            "'App\\Model\\Foo'" to "App\\Model\\Foo",
        )) {
            assertEquals(value, fqn, scalar("- $value").classFqn)
        }
    }

    fun testNoClassName() {
        for (value in listOf("Foo", "@foo", "*Data", "App\\*", "%appDir%\\Foo", "src/App\\Foo", "../App\\Foo")) {
            assertNull(value, scalar("- $value").classFqn)
        }
    }

    fun testKeyClassName() {
        assertEquals("App\\Model\\Foo", scalar("App\\Model\\Foo-bar: 1").classFqn)
    }

    fun testReferenceCoversShortName() {
        for (value in listOf("App\\Model\\Foo", "@App\\Model\\Foo::create", "App\\Model\\Foo-bar", "'App\\Model\\Foo'")) {
            val scalar = scalar("- $value")
            assertEquals(value, "Foo", scalar.reference!!.rangeInElement.substring(scalar.text))
        }
    }

    private fun scalar(text: String): NeonScalarImpl {
        val file = createPsiFile("config", text)
        return PsiTreeUtil.findChildrenOfType(file, NeonScalarImpl::class.java).first()
    }
}
