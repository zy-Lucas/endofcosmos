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

/**
 * Conditional expression.
 */
public class CondExpr extends net.endofcosmos.sword.agent.javassist.compiler.ast.ASTList {
    /** default serialVersionUID */
    private static final long serialVersionUID = 1L;

    public CondExpr(net.endofcosmos.sword.agent.javassist.compiler.ast.ASTree cond, net.endofcosmos.sword.agent.javassist.compiler.ast.ASTree thenp, net.endofcosmos.sword.agent.javassist.compiler.ast.ASTree elsep, int lineNumber) {
        super(cond, new net.endofcosmos.sword.agent.javassist.compiler.ast.ASTList(thenp, new ASTList(elsep, lineNumber), lineNumber), lineNumber);
    }

    public net.endofcosmos.sword.agent.javassist.compiler.ast.ASTree condExpr() { return head(); }

    public void setCond(net.endofcosmos.sword.agent.javassist.compiler.ast.ASTree t) { setHead(t); }

    public net.endofcosmos.sword.agent.javassist.compiler.ast.ASTree thenExpr() { return tail().head(); }

    public void setThen(net.endofcosmos.sword.agent.javassist.compiler.ast.ASTree t) { tail().setHead(t); }

    public net.endofcosmos.sword.agent.javassist.compiler.ast.ASTree elseExpr() { return tail().tail().head(); }

    public void setElse(ASTree t) { tail().tail().setHead(t); }

    @Override
    public String getTag() { return "?:"; }

    @Override
    public void accept(Visitor v) throws CompileError { v.atCondExpr(this); }
}
