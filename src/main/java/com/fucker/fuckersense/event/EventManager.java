package com.fucker.fuckersense.event;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class EventManager {
    private final Map<Class<? extends Event>, List<EventListener>> listeners = new HashMap<>();

    public void register(Object object) {
        for (Method method : object.getClass().getDeclaredMethods()) {
            if (method.isAnnotationPresent(EventTarget.class)) {
                Class<?>[] params = method.getParameterTypes();
                if (params.length == 1 && Event.class.isAssignableFrom(params[0])) {
                    @SuppressWarnings("unchecked")
                    Class<? extends Event> eventClass = (Class<? extends Event>) params[0];
                    listeners.computeIfAbsent(eventClass, k -> new CopyOnWriteArrayList<>())
                             .add(new EventListener(object, method));
                }
            }
        }
    }

    public void unregister(Object object) {
        for (List<EventListener> listenerList : listeners.values()) {
            listenerList.removeIf(listener -> listener.getObject() == object);
        }
    }

    @SuppressWarnings("unchecked")
    public <T extends Event> T post(T event) {
        List<EventListener> eventListeners = listeners.get(event.getClass());
        if (eventListeners != null) {
            for (EventListener listener : eventListeners) {
                try {
                    listener.getMethod().invoke(listener.getObject(), event);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return event;
    }

    private static class EventListener {
        private final Object object;
        private final Method method;

        public EventListener(Object object, Method method) {
            this.object = object;
            this.method = method;
            this.method.setAccessible(true);
        }

        public Object getObject() {
            return object;
        }

        public Method getMethod() {
            return method;
        }
    }
}
