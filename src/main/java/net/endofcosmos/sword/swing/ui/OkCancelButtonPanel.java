/*
 * Copyright (c) 2000, 2008, Oracle and/or its affiliates. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 *
 */


package net.endofcosmos.sword.swing.ui;

import net.endofcosmos.sword.swing.action.CancelAction;
import net.endofcosmos.sword.swing.action.DelegateAction;
import net.endofcosmos.sword.swing.action.OkAction;

import javax.swing.*;
import java.awt.event.ActionListener;

// Referenced classes of package net.endofcosmos.sword.swing.ui:
//            CommonUI

public class OkCancelButtonPanel extends JPanel
{

    public OkCancelButtonPanel(ActionListener listener)
    {
        DelegateAction okAction = new OkAction();
        okAction.addActionListener(listener);
        DelegateAction cancelAction = new CancelAction();
        cancelAction.addActionListener(listener);
        add(net.endofcosmos.sword.swing.ui.CommonUI.createButton(okAction));
        add(net.endofcosmos.sword.swing.ui.CommonUI.createButton(cancelAction));
    }

    public static final String OK_COMMAND = "ok-command";
    public static final String CANCEL_COMMAND = "cancel-command";

}
