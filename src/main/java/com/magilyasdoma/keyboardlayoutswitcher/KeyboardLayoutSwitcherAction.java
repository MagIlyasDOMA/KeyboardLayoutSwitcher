package com.magilyasdoma.keyboardlayoutswitcher;

import com.intellij.openapi.actionSystem.*;
import com.intellij.openapi.editor.*;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.command.WriteCommandAction;
import org.jetbrains.annotations.NotNull;

public class KeyboardLayoutSwitcherAction extends AnAction {

    // Таблицы соответствия символов QWERTY -> ЙЦУКЕН
    private static final String QWERTY_LOWER = "qwertyuiop[]asdfghjkl;'zxcvbnm,./";
    private static final String RUSSIAN_LOWER = "йцукенгшщзхъфывапролджэячсмитьбю";

    private static final String QWERTY_UPPER = "QWERTYUIOP{}ASDFGHJKL:\"ZXCVBNM<>?";
    private static final String RUSSIAN_UPPER = "ЙЦУКЕНГШЩЗХЪФЫВАПРОЛДЖЭЯЧСМИТЬБЮ";

    /**
     * Указываем, что действие должно выполняться в фоновом потоке (BGT)
     * Это современный способ вместо устаревшего EDT-only подхода
     */
    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.BGT;
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        // Получаем редактор и проект с использованием современного API
        DataContext dataContext = e.getDataContext();
        Editor editor = dataContext.getData(CommonDataKeys.EDITOR);
        Project project = dataContext.getData(CommonDataKeys.PROJECT);

        if (project == null || editor == null) return;

        // Получаем модель выделения
        SelectionModel selectionModel = editor.getSelectionModel();
        String selectedText = selectionModel.getSelectedText();

        if (selectedText == null || selectedText.isEmpty()) return;

        // Преобразуем раскладку
        String convertedText = convertLayout(selectedText);

        // Получаем документ и позиции выделения
        Document document = editor.getDocument();
        int start = selectionModel.getSelectionStart();
        int end = selectionModel.getSelectionEnd();

        // Заменяем текст с использованием современного синтаксиса lambda
        final int finalStart = start;
        final int finalEnd = end;
        WriteCommandAction.runWriteCommandAction(project, () ->
                document.replaceString(finalStart, finalEnd, convertedText)
        );

        // Снимаем выделение
        selectionModel.removeSelection();
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        // Определяем, когда пункт меню должен быть виден и активен
        DataContext dataContext = e.getDataContext();
        Project project = dataContext.getData(CommonDataKeys.PROJECT);
        Editor editor = dataContext.getData(CommonDataKeys.EDITOR);

        boolean enabled = project != null &&
                editor != null &&
                editor.getSelectionModel().hasSelection();

        e.getPresentation().setEnabledAndVisible(enabled);
    }

    /**
     * Преобразует текст из одной раскладки в другую
     * Автоматически определяет текущую раскладку и конвертирует в противоположную
     */
    private String convertLayout(String text) {
        StringBuilder result = new StringBuilder();

        for (char ch : text.toCharArray()) {
            int index;

            // Проверяем нижний регистр QWERTY
            if ((index = QWERTY_LOWER.indexOf(ch)) != -1)
                result.append(RUSSIAN_LOWER.charAt(index));
            // Проверяем верхний регистр QWERTY
            else if ((index = QWERTY_UPPER.indexOf(ch)) != -1)
                result.append(RUSSIAN_UPPER.charAt(index));
            // Проверяем нижний регистр ЙЦУКЕН (обратное преобразование)
            else if ((index = RUSSIAN_LOWER.indexOf(ch)) != -1)
                result.append(QWERTY_LOWER.charAt(index));
            // Проверяем верхний регистр ЙЦУКЕН
            else if ((index = RUSSIAN_UPPER.indexOf(ch)) != -1)
                result.append(QWERTY_UPPER.charAt(index));
            // Остальные символы (цифры, знаки препинания) оставляем без изменений
            else result.append(ch);
        }

        return result.toString();
    }
}