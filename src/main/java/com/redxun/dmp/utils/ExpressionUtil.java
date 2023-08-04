package com.redxun.dmp.utils;

import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.entity.expression.AdvancedExpressionLexer;
import com.redxun.dmp.entity.expression.AdvancedExpressionParser;
import com.redxun.dmp.entity.expression.AdvancedExpressionScanner;
import com.redxun.dmp.entity.expression.AdvancedExpressionWalker;
import com.redxun.dmp.entity.repository.RepositoryBase;
import com.redxun.dmp.entity.repository.WalkerWrapper;
import com.redxun.dmp.entity.scene.SceneProperty;
import com.redxun.dmp.exception.ExceptionItem;
import lombok.extern.slf4j.Slf4j;
import org.antlr.runtime.ANTLRInputStream;
import org.antlr.runtime.CommonTokenStream;
import org.antlr.runtime.tree.CommonTree;
import org.antlr.runtime.tree.CommonTreeNodeStream;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.locks.ReentrantLock;

@Slf4j
public class ExpressionUtil {

    public static List<ExceptionItem> buildAndPut(RepositoryBase Repository, SceneProperty sp, String expression, JSONObject CriteriaObject)
            throws Exception {
        List<ExceptionItem> exceptionList = new CopyOnWriteArrayList<ExceptionItem>();
        ANTLRInputStream input = new ANTLRInputStream(new ByteArrayInputStream((expression + "$").getBytes()));
        AdvancedExpressionLexer lexer = new AdvancedExpressionLexer(input);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        AdvancedExpressionParser parser = new AdvancedExpressionParser(tokens);
        AdvancedExpressionParser.prog_return r = parser.prog();
        CommonTree t = (CommonTree) r.getTree();
        CommonTreeNodeStream nodes = new CommonTreeNodeStream(t);
        nodes.setTokenStream(tokens);

        AdvancedExpressionScanner scanner = new AdvancedExpressionScanner(nodes);
        scanner.prog();
        for (String var : scanner.varDict.keySet()) {
            if (!CriteriaObject.containsKey(var)) {
                ExceptionItem MyException = new ExceptionItem(PathUtil.getPropertyPath(Repository, sp), "var: " + var + " not exist in Criteria",
                        null);
                exceptionList.add(MyException);
            }
        }
        for (String varString : scanner.varStringDict.keySet()) {
            if (!CriteriaObject.containsKey(varString)) {
                ExceptionItem MyException = new ExceptionItem(PathUtil.getPropertyPath(Repository, sp),
                        "varString: " + varString + " not exist in Criteria", null);
                exceptionList.add(MyException);
            }
        }
        if (Repository.check_Criteria_useless_item) {
            for (String var : CriteriaObject.keySet()) {
                if (var.startsWith("string_")) {
                    if (!scanner.varStringDict.containsKey(var)) {
                        ExceptionItem MyException = new ExceptionItem(PathUtil.getPropertyPath(Repository, sp),
                                "varString: " + var + " not exist in expression", null);
                        exceptionList.add(MyException);
                    }
                } else {
                    if (!scanner.varDict.containsKey(var)) {
                        ExceptionItem MyException = new ExceptionItem(PathUtil.getPropertyPath(Repository, sp),
                                "var: " + var + " not exist in expression", null);
                        exceptionList.add(MyException);
                    }
                }
            }
        }
        WalkerWrapper WalkerWrapper = new WalkerWrapper();
        WalkerWrapper.walker = new AdvancedExpressionWalker(nodes);
        WalkerWrapper.lock = new ReentrantLock(true);
        WalkerList WalkerList = new WalkerList(expression, 16);

        Repository.p2varDict.put(sp, scanner.varDict);
        Repository.p2varStringDict.put(sp, scanner.varStringDict);
        Repository.p2walker1.put(sp, WalkerWrapper);
        Repository.p2walker2.put(sp, WalkerList);

        return exceptionList;
    }

    public static void run(String expression) throws Exception {
        ANTLRInputStream input = new ANTLRInputStream(new ByteArrayInputStream((expression + "$").getBytes()));
        AdvancedExpressionLexer lexer = new AdvancedExpressionLexer(input);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        AdvancedExpressionParser parser = new AdvancedExpressionParser(tokens);
        AdvancedExpressionParser.prog_return r = parser.prog();
        CommonTree t = (CommonTree) r.getTree();

        CommonTreeNodeStream nodes = new CommonTreeNodeStream(t);
        nodes.setTokenStream(tokens);

        AdvancedExpressionScanner scanner = new AdvancedExpressionScanner(nodes);
        scanner.prog();
        for (String var : scanner.varDict.keySet()) {
            log.info("var: " + var);
        }

        AdvancedExpressionWalker walker = new AdvancedExpressionWalker(nodes);
        walker.reset();
        for (String var : scanner.varDict.keySet()) {
            walker.put(var, 1.0);
        }
        log.info("" + walker.prog());
    }
}
