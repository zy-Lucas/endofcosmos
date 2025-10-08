/*
 * Javassist, a Java-bytecode translator toolkit.
 * Copyright (C) 1999- Shigeru Chiba. All Rights Reserved.
 *
 * The contents of this file are subject to the Mozilla Public License Version
 * 1.1 (the "License"); you may not use this file except in compliance with
 * the License.  Alternatively, the contents of this file may be used under
 * the terms of the GNU Lesser General Public License Version 2.1 or later,
 * or the Apache License Version 2.0.
 *
 * Software distributed under the License is distributed on an "AS IS" basis,
 * WITHOUT WARRANTY OF ANY KIND, either express or implied. See the License
 * for the specific language governing rights and limitations under the
 * License.
 */

package net.endofcosmos.sword.agent.javassist.compiler.ast;

import net.endofcosmos.sword.agent.javassist.compiler.CompileError;

public class MethodDecl extends net.endofcosmos.sword.agent.javassist.compiler.ast.ASTList {
    /** default serialVersionUID */
    private static final long serialVersionUID = 1L;
    public static final String initName = "<init>";

    public MethodDecl(ASTree _head, net.endofcosmos.sword.agent.javassist.compiler.ast.ASTList _tail, int lineNumber) {
        super(_head, _tail, lineNumber);
    }

    public boolean isConstructor() {
        Symbol sym = getReturn().getVariable();
        return sym != null && initName.equals(sym.get());
    }

    public net.endofcosmos.sword.agent.javassist.compiler.ast.ASTList getModifiers() { return (net.endofcosmos.sword.agent.javassist.compiler.ast.ASTList)getLeft(); }

    public net.endofcosmos.sword.agent.javassist.compiler.ast.Declarator getReturn() { return (Declarator)tail().head(); }

    public net.endofcosmos.sword.agent.javassist.compiler.ast.ASTList getParams() { return (net.endofcosmos.sword.agent.javassist.compiler.ast.ASTList)sublist(2).head(); }

    public net.endofcosmos.sword.agent.javassist.compiler.ast.ASTList getThrows() { return (ASTList)sublist(3).head(); }

    public net.endofcosmos.sword.agent.javassist.compiler.ast.Stmnt getBody() { return (Stmnt)sublist(4).head(); }

    @Override
    public void accept(Visitor v) throws CompileError {
        v.atMethodDecl(this);
    }
}
