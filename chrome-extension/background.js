const MENU_ID = "translate-to-darija";

chrome.runtime.onInstalled.addListener(() => {
  chrome.contextMenus.create({
    id: MENU_ID,
    title: "Translate to Darija",
    contexts: ["selection", "page"]
  });
  chrome.sidePanel.setPanelBehavior({ openPanelOnActionClick: true });
});

async function openPanelWithText(tabId, text) {
  await chrome.storage.session.set({ pendingText: text || "" });
  if (tabId) {
    await chrome.sidePanel.open({ tabId });
  }
  chrome.runtime.sendMessage({ type: "SELECTION", text: text || "" }).catch(() => {});
}

chrome.contextMenus.onClicked.addListener(async (info, tab) => {
  if (info.menuItemId !== MENU_ID) {
    return;
  }
  const selected = (info.selectionText || "").trim();
  await openPanelWithText(tab && tab.id, selected);
});

chrome.action.onClicked.addListener(async (tab) => {
  let selected = "";
  if (tab && tab.id) {
    try {
      const [{ result }] = await chrome.scripting.executeScript({
        target: { tabId: tab.id },
        func: () => window.getSelection().toString()
      });
      selected = (result || "").trim();
    } catch (e) {
      selected = "";
    }
  }
  await openPanelWithText(tab && tab.id, selected);
});
