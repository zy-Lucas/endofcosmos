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

package net.endofcosmos.sword.agent.javassist.scopedpool;

import net.endofcosmos.sword.agent.javassist.ClassPool;

/**
 * An implementation of factory.
 *
 * @author <a href="kabir.khan@jboss.com">Kabir Khan</a>
 * @version $Revision: 1.5 $
 */
public class ScopedClassPoolFactoryImpl implements ScopedClassPoolFactory {
    /**
     * Makes an instance.
     */
    public net.endofcosmos.sword.agent.javassist.scopedpool.ScopedClassPool create(ClassLoader cl, ClassPool src,
                                                       net.endofcosmos.sword.agent.javassist.scopedpool.ScopedClassPoolRepository repository) {
        return new net.endofcosmos.sword.agent.javassist.scopedpool.ScopedClassPool(cl, src, repository, false);
    }

    /**
     * Makes an instance.
     */
    public net.endofcosmos.sword.agent.javassist.scopedpool.ScopedClassPool create(ClassPool src,
                                                       ScopedClassPoolRepository repository) {
        return new ScopedClassPool(null, src, repository, true);
    }
}
