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
import net.endofcosmos.sword.agent.javassist.compiler.TokenId;

/**
 * Variable declarator.
 */
public class Declarator extends net.endofcosmos.sword.agent.javassist.compiler.ast.ASTList implements TokenId {
    /** default serialVersionUID */
    private static final long serialVersionUID = 1L;
    protected int varType;
    protected int arrayDim;
    protected int localVar;
    protected String qualifiedClass;    // JVM-internal representation

    public Declarator(int type, int dim, int lineNumber) {
        super(null, lineNumber);
        varType = type;
        arrayDim = dim;
        localVar = -1;
        qualifiedClass = null;
    }

    public Declarator(net.endofcosmos.sword.agent.javassist.compiler.ast.ASTList className, int dim, int lineNumber) {
        super(null, lineNumber);
        varType = CLASS;
        arrayDim = dim;
        localVar = -1;
        qualifiedClass = astToClassName(className, '/');
    }

    /* For declaring a pre-defined? local variable.
     */
    public Declarator(int type, String jvmClassName, int dim,
                      int var, net.endofcosmos.sword.agent.javassist.compiler.ast.Symbol sym, int lineNumber) {
        super(null, lineNumber);
        varType = type;
        arrayDim = dim;
        localVar = var;
        qualifiedClass = jvmClassName;
        setLeft(sym);
        append(this, null, lineNumber);     // initializer
    }

    public Declarator make(net.endofcosmos.sword.agent.javassist.compiler.ast.Symbol sym, int dim, net.endofcosmos.sword.agent.javassist.compiler.ast.ASTree init, int lineNumber) {
        Declarator d = new Declarator(this.varType, this.arrayDim + dim, lineNumber);
        d.qualifiedClass = this.qualifiedClass;
        d.setLeft(sym);
        append(d, init, lineNumber);
        return d;
    }

    /* Returns CLASS, BOOLEAN, BYTE, CHAR, SHORT, INT, LONG, FLOAT,
     * or DOUBLE (or VOID)
     */
    public int getType() { return varType; }

    public int getArrayDim() { return arrayDim; }

    public void addArrayDim(int d) { arrayDim += d; }

    public String getClassName() { return qualifiedClass; }

    public void setClassName(String s) { qualifiedClass = s; }

    public net.endofcosmos.sword.agent.javassist.compiler.ast.Symbol getVariable() { return (net.endofcosmos.sword.agent.javassist.compiler.ast.Symbol)getLeft(); }

    public void setVariable(net.endofcosmos.sword.agent.javassist.compiler.ast.Symbol sym) { setLeft(sym); }

    public net.endofcosmos.sword.agent.javassist.compiler.ast.ASTree getInitializer() {
        net.endofcosmos.sword.agent.javassist.compiler.ast.ASTList t = tail();
        if (t != null)
            return t.head();
        return null;
    }

    public void setLocalVar(int n) { localVar = n; }

    public int getLocalVar() { return localVar; }

    @Override
    public String getTag() { return "decl"; }

    @Override
    public void accept(Visitor v) throws CompileError {
        v.atDeclarator(this);
    }

    public static String astToClassName(net.endofcosmos.sword.agent.javassist.compiler.ast.ASTList name, char sep) {
        if (name == null)
            return null;

        StringBuilder sbuf = new StringBuilder();
        astToClassName(sbuf, name, sep);
        return sbuf.toString();
    }

    private static void astToClassName(StringBuilder sbuf, net.endofcosmos.sword.agent.javassist.compiler.ast.ASTList name,
                                       char sep) {
        for (;;) {
            ASTree h = name.head();
            if (h instanceof net.endofcosmos.sword.agent.javassist.compiler.ast.Symbol)
                sbuf.append(((Symbol)h).get());
            else if (h instanceof net.endofcosmos.sword.agent.javassist.compiler.ast.ASTList)
                astToClassName(sbuf, (ASTList)h, sep);

            name = name.tail();
            if (name == null)
                break;

            sbuf.append(sep);
        }
    }
}
