package dev.noctud.neon.psi.impl.elements

import com.intellij.lang.ASTNode
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiReference
import com.intellij.psi.impl.source.tree.LeafPsiElement
import dev.noctud.neon.ext.isTranslation
import dev.noctud.neon.lexer._NeonTypes
import dev.noctud.neon.psi.elements.NeonScalar
import dev.noctud.neon.reference.NeonScalarReference

class NeonScalarImpl(astNode: ASTNode) : NeonPsiElementImpl(astNode), NeonScalar {
    override val valueText: String
        get() {
            var text = firstChild.text
            if (firstChild is LeafPsiElement && (firstChild as LeafPsiElement).elementType === _NeonTypes.T_STRING) {
                text = text.substring(1, text.length - 1)
            }

            return text
        }

    /**
     * The PHP class FQN the scalar starts with, after an optional @ prefix, or null.
     * Text after the name, such as `::method`, is not part of it.
     */
    val classFqn: String?
        get() = classNameRange?.substring(valueText)

    /** Where [classFqn] is in [valueText]. A name without a backslash is no FQN. */
    val classNameRange: TextRange?
        get() {
            val name = CLASS_NAME.find(valueText)?.groups?.get(1) ?: return null
            if (!name.value.contains('\\')) return null

            return TextRange(name.range.first, name.range.last + 1)
        }

    override fun getName(): String {
        return valueText
    }

    override fun getReference(): PsiReference? {
        // Catalogue values are prose — renaming a class must not rewrite a translation
        if (containingFile.isTranslation()) return null
        val name = classNameRange ?: return null
        val fqn = name.substring(valueText)

        // Only the short name, so an inline rename keeps the namespace. A quoted value starts after its quote.
        val valueStart = if (firstChild.node.elementType === _NeonTypes.T_STRING) 1 else 0
        val shortNameStart = name.startOffset + fqn.lastIndexOf('\\') + 1
        return NeonScalarReference(this, TextRange(shortNameStart, name.endOffset).shiftRight(valueStart), true, fqn)
    }

    companion object {
        // A PHP name is a letter, underscore or non-ASCII character, then also digits
        private val CLASS_NAME = Regex("""^@?(\\?[A-Za-z_\x80-￿][A-Za-z0-9_\x80-￿]*(?:\\[A-Za-z_\x80-￿][A-Za-z0-9_\x80-￿]*)*)""")
    }
}
